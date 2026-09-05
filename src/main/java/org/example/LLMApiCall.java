// Updated AI result extraction
package org.example;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LLMApiCall {

    public static void main(String[] args) throws Exception {

        // Create database table
        Database.createTable();

        // Get API key
        String apiKey = System.getenv("OPENAI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("ERROR: OPENAI_API_KEY is not set.");
            return;
        }

        // Transaction information
        double amount = 2000;
        String description = "Flight ticket";
        String category = "Travel";

        // Create HTTP client
        HttpClient client = HttpClient.newHttpClient();

        // AI request
        String requestBody = """
                {
                  "model": "gpt-5.6-luna",
                  "input": "You are an AI Finance Compliance Assistant. Analyze this transaction using ONLY the information provided. Determine the appropriate category, whether it is misclassified, whether documentation is missing, and whether there is an anomaly. Do not invent receipts, transactions, or financial information. If documentation information is not provided, set missing_documentation to unknown. Confidence must be between 0 and 1. Return only valid JSON with exactly these fields: category, misclassified, missing_documentation, anomaly, reason, confidence. Transaction: Amount: ₹2000, Description: Flight ticket, Current Category: Travel.",
                  "text": {
                    "format": {
                      "type": "json_object"
                    }
                  }
                }
                """;

        // Create request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/responses"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        // Send request
        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("Status code: " + response.statusCode());

        if (response.statusCode() != 200) {
            System.out.println("API request failed.");
            System.out.println(response.body());
            return;
        }

        // Get complete API response
        // Extract AI result
        String responseBody = response.body();

        int textPosition = responseBody.indexOf("\"text\"");

        if (textPosition != -1) {

            // Find the first quote after "text":
            int firstQuote = responseBody.indexOf("\"", textPosition + 6);

            if (firstQuote != -1) {

                StringBuilder result = new StringBuilder();
                boolean escaped = false;

                for (int i = firstQuote + 1; i < responseBody.length(); i++) {

                    char current = responseBody.charAt(i);

                    if (escaped) {

                        if (current == '"') {
                            result.append('"');
                        } else if (current == '\\') {
                            result.append('\\');
                        } else if (current == 'n') {
                            result.append('\n');
                        } else if (current == 'r') {
                            result.append('\r');
                        } else if (current == 't') {
                            result.append('\t');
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

                System.out.println();
                System.out.println("AI Result:");
                System.out.println(aiResult);
                System.out.println();

                Database.saveTransaction(
                        amount,
                        description,
                        category,
                        aiResult
                );

                System.out.println("Transaction saved successfully!");

            } else {
                System.out.println("Could not find AI text.");
            }

        } else {
            System.out.println("Could not find text field.");
        }
    }
}