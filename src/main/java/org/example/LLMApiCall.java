package org.example;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LLMApiCall {

    public static void main(String[] args) throws Exception {

        // 1. Create the database table
        Database.createTable();

        // 2. Get API key from environment variable
        String apiKey = System.getenv("OPENAI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("ERROR: OPENAI_API_KEY is not set.");
            return;
        }

        // 3. Transaction information
        double amount = 2000;
        String description = "Flight ticket";
        String category = "Travel";

        // 4. Create HTTP client
        HttpClient client = HttpClient.newHttpClient();

        // 5. AI request
        String requestBody = """
                {
                  "model": "gpt-5.6-luna",
                  "input": "You are an AI Finance Compliance Assistant. Analyze the following transaction using ONLY the information provided. Determine: 1. appropriate category, 2. whether it is misclassified, 3. whether documentation is missing, and 4. whether there is an anomaly. Do not invent receipts, transactions, or financial information. If documentation information is not provided, set missing_documentation to unknown. Confidence must be between 0 and 1. Return only valid JSON with exactly these fields: category, misclassified, missing_documentation, anomaly, reason, confidence. Transaction: Amount: ₹2000, Description: Flight ticket, Current Category: Travel."
                }
                """;

        // 6. Create HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/responses"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        // 7. Send request
        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // 8. Print status
        System.out.println("Status code: " + response.statusCode());

        // 9. Process successful response
        if (response.statusCode() == 200) {

            String responseBody = response.body();

            // Find the AI output text
            String marker = "\"text\":\"";
            int start = responseBody.indexOf(marker);

            if (start != -1) {

                start = start + marker.length();

                StringBuilder result = new StringBuilder();
                boolean escaped = false;

                for (int i = start; i < responseBody.length(); i++) {

                    char current = responseBody.charAt(i);

                    if (escaped) {

                        if (current == '"') {
                            result.append('"');
                        } else if (current == '\\') {
                            result.append('\\');
                        } else if (current == 'n') {
                            result.append('\n');
                        } else {
                            result.append(current);
                        }

                        escaped = false;

                    } else {

                        if (current == '\\') {
                            escaped = true;
                        } else if (current == '"') {
                            break;
                        } else {
                            result.append(current);
                        }
                    }
                }

                String aiResult = result.toString().trim();

                System.out.println("AI Result:");
                System.out.println(aiResult);

                // 10. Save transaction and AI result
                Database.saveTransaction(
                        amount,
                        description,
                        category,
                        aiResult
                );

                System.out.println("Transaction saved successfully!");

            } else {
                System.out.println("Could not extract AI result.");
                System.out.println(responseBody);
            }

        } else {

            // API error
            System.out.println("API request failed.");
            System.out.println(response.body());
        }
    }
}