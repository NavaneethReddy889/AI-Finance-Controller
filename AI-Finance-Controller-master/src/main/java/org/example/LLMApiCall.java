package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Entry point for the AI Finance Controller.
 *
 * <p>Accepts a financial transaction (via CLI arguments or interactive prompt),
 * sends it to the OpenAI Chat Completions API for compliance analysis,
 * stores the result in a local SQLite database, and prints a formatted report.
 *
 * <h2>Usage</h2>
 * <pre>
 *   # Interactive mode
 *   mvn exec:java
 *
 *   # CLI argument mode: amount description category
 *   mvn exec:java -Dexec.args="2000 'Flight ticket' Travel"
 *
 *   # Fat-JAR mode
 *   java -jar target/ai-finance-controller-1.0.0.jar 2000 "Flight ticket" Travel
 * </pre>
 *
 * <h2>Environment variables</h2>
 * <ul>
 *   <li>{@code OPENAI_API_KEY} — required; your OpenAI secret key.</li>
 *   <li>{@code OPENAI_MODEL}   — optional; defaults to {@code gpt-4o-mini}.</li>
 * </ul>
 */
public class LLMApiCall {

    static final String API_URL      = "https://api.openai.com/v1/chat/completions";
    static final String DEFAULT_MODEL = "gpt-4o-mini";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // ── Entry point ───────────────────────────────────────────────────────────

    public static void main(String[] args) throws Exception {
        // 1. Initialise database
        Database.createTable();

        // 2. Validate API key
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("ERROR: OPENAI_API_KEY environment variable is not set.");
            System.err.println("  Linux/macOS : export OPENAI_API_KEY=\"sk-...\"");
            System.err.println("  Windows     : set OPENAI_API_KEY=sk-...");
            System.exit(1);
        }

        // 3. Determine model
        String model = System.getenv("OPENAI_MODEL");
        if (model == null || model.isBlank()) {
            model = DEFAULT_MODEL;
        }

        // 4. Collect transaction details
        Transaction tx = resolveTransaction(args);
        System.out.println("\nAnalysing: " + tx);
        System.out.println("Model    : " + model);

        // 5. Call OpenAI
        String aiJson = callOpenAI(tx, apiKey, model);

        // 6. Parse and display result
        AIAssessment assessment = MAPPER.readValue(aiJson, AIAssessment.class);
        System.out.println(assessment);

        // 7. Persist to SQLite
        Database.saveTransaction(tx.amount(), tx.description(), tx.category(), aiJson);
        System.out.println("\n✅  Transaction saved to finance.db");

        // 8. Offer history view
        System.out.print("\nView transaction history? [y/N] ");
        Scanner sc = new Scanner(System.in);
        String answer = sc.nextLine().trim();
        if ("y".equalsIgnoreCase(answer)) {
            Database.printHistory();
        }
    }

    // ── Package-visible helpers (testable without mocking HTTP) ──────────────

    /**
     * Returns a {@link Transaction} built from CLI args, or by prompting the user
     * interactively when fewer than 3 args are supplied.
     */
    static Transaction resolveTransaction(String[] args) {
        if (args.length >= 3) {
            double amount = Double.parseDouble(args[0]);
            return new Transaction(amount, args[1], args[2]);
        }

        Scanner sc = new Scanner(System.in);
        System.out.println("\n── New Transaction ──────────────────────────────────────────");
        System.out.print("  Amount (₹)   : ");
        double amount = Double.parseDouble(sc.nextLine().trim());
        System.out.print("  Description  : ");
        String description = sc.nextLine().trim();
        System.out.print("  Category     : ");
        String category = sc.nextLine().trim();
        System.out.println("─────────────────────────────────────────────────────────────");
        return new Transaction(amount, description, category);
    }

    /**
     * Builds the JSON request body, calls the OpenAI Chat Completions API,
     * and returns the raw JSON string from the assistant's reply.
     */
    static String callOpenAI(Transaction tx, String apiKey, String model) throws Exception {
        String systemPrompt =
                "You are an AI Finance Compliance Assistant. " +
                "Analyse only the transaction data provided. " +
                "Do not invent receipts or additional context. " +
                "Return ONLY valid JSON — no markdown, no code fences.";

        String userPrompt = String.format(
                "Analyse this transaction and return a JSON object with exactly these fields: " +
                "category (string), misclassified (boolean), missing_documentation (string or \"unknown\"), " +
                "anomaly (boolean), reason (string), confidence (float 0–1). " +
                "Transaction — Amount: ₹%.2f, Description: %s, Current Category: %s.",
                tx.amount(), tx.description(), tx.category());

        // Build request body using Jackson so quoting/escaping is always correct
        String requestBody = MAPPER.writeValueAsString(Map.of(
                "model", model,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user",   "content", userPrompt)
                )
        ));

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("API error " + response.statusCode() + ": " + response.body());
            throw new RuntimeException("OpenAI API returned HTTP " + response.statusCode());
        }

        return extractContent(response.body());
    }

    /**
     * Extracts the assistant's message content from a Chat Completions response body.
     *
     * @param responseBody raw JSON string from the API
     * @return the content string from {@code choices[0].message.content}
     */
    static String extractContent(String responseBody) throws Exception {
        JsonNode root = MAPPER.readTree(responseBody);
        JsonNode content = root.path("choices").get(0).path("message").path("content");
        if (content.isMissingNode()) {
            throw new IllegalArgumentException("Unexpected API response shape — 'content' field not found.");
        }
        return content.asText();
    }
}
