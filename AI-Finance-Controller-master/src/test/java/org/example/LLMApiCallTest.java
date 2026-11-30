package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LLMApiCall} and related model classes.
 *
 * <p>These tests do <em>not</em> make real HTTP calls — they test the parsing
 * and construction logic that can be verified without a live API key.
 */
class LLMApiCallTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // ── resolveTransaction (from args) ────────────────────────────────────────

    @Test
    @DisplayName("resolveTransaction() builds a Transaction from CLI args")
    void resolveTransaction_fromArgs() {
        Transaction tx = LLMApiCall.resolveTransaction(new String[]{"2000", "Flight ticket", "Travel"});
        assertEquals(2000.0, tx.amount());
        assertEquals("Flight ticket", tx.description());
        assertEquals("Travel", tx.category());
    }

    @Test
    @DisplayName("resolveTransaction() with decimal amount parses correctly")
    void resolveTransaction_decimalAmount() {
        Transaction tx = LLMApiCall.resolveTransaction(new String[]{"1234.56", "Hotel", "Accommodation"});
        assertEquals(1234.56, tx.amount(), 0.001);
    }

    @Test
    @DisplayName("resolveTransaction() with non-numeric amount throws NumberFormatException")
    void resolveTransaction_invalidAmountThrows() {
        assertThrows(NumberFormatException.class, () ->
                LLMApiCall.resolveTransaction(new String[]{"not-a-number", "Coffee", "Food"})
        );
    }

    // ── extractContent ────────────────────────────────────────────────────────

    @Test
    @DisplayName("extractContent() extracts assistant message from a valid Chat Completions response")
    void extractContent_validResponse() throws Exception {
        String fakeResponse = """
                {
                  "id": "chatcmpl-123",
                  "choices": [
                    {
                      "index": 0,
                      "message": {
                        "role": "assistant",
                        "content": "{\\"category\\":\\"Travel\\",\\"misclassified\\":false}"
                      },
                      "finish_reason": "stop"
                    }
                  ]
                }
                """;

        String content = LLMApiCall.extractContent(fakeResponse);
        assertEquals("{\"category\":\"Travel\",\"misclassified\":false}", content);
    }

    @Test
    @DisplayName("extractContent() throws when the 'choices' array is absent")
    void extractContent_missingChoicesThrows() {
        String badResponse = "{\"error\": {\"message\": \"Invalid API key\"}}";
        assertThrows(Exception.class, () -> LLMApiCall.extractContent(badResponse));
    }

    // ── AIAssessment deserialisation ──────────────────────────────────────────

    @Test
    @DisplayName("AIAssessment deserialises a well-formed JSON object correctly")
    void aiAssessment_deserializesCorrectly() throws Exception {
        String json = """
                {
                  "category": "Travel",
                  "misclassified": false,
                  "missing_documentation": "unknown",
                  "anomaly": false,
                  "reason": "Description matches the supplied category.",
                  "confidence": 0.95
                }
                """;

        AIAssessment a = MAPPER.readValue(json, AIAssessment.class);

        assertEquals("Travel", a.getCategory());
        assertFalse(a.isMisclassified());
        assertEquals("unknown", a.getMissingDocumentation());
        assertFalse(a.isAnomaly());
        assertEquals(0.95, a.getConfidence(), 0.001);
        assertNotNull(a.getReason());
    }

    @Test
    @DisplayName("AIAssessment ignores unknown JSON fields without throwing")
    void aiAssessment_ignoresUnknownFields() {
        String json = """
                {
                  "category": "Food",
                  "misclassified": true,
                  "missing_documentation": "receipt required",
                  "anomaly": false,
                  "reason": "Mismatch",
                  "confidence": 0.8,
                  "unknown_future_field": "value"
                }
                """;

        assertDoesNotThrow(() -> MAPPER.readValue(json, AIAssessment.class));
    }

    @Test
    @DisplayName("AIAssessment.toString() contains key labels")
    void aiAssessment_toStringContainsLabels() throws Exception {
        String json = """
                {
                  "category": "Travel",
                  "misclassified": false,
                  "missing_documentation": "unknown",
                  "anomaly": false,
                  "reason": "OK",
                  "confidence": 0.9
                }
                """;
        AIAssessment a = MAPPER.readValue(json, AIAssessment.class);
        String output = a.toString();

        assertTrue(output.contains("Category"));
        assertTrue(output.contains("Confidence"));
        assertTrue(output.contains("Travel"));
    }

    // ── Transaction record ────────────────────────────────────────────────────

    @Test
    @DisplayName("Transaction record stores and returns all fields")
    void transaction_storesFields() {
        Transaction tx = new Transaction(500.0, "Taxi", "Transport");
        assertEquals(500.0, tx.amount());
        assertEquals("Taxi", tx.description());
        assertEquals("Transport", tx.category());
    }

    @Test
    @DisplayName("Transaction rejects negative amounts")
    void transaction_rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(-100, "Bad", "Misc"));
    }

    @Test
    @DisplayName("Transaction rejects blank description")
    void transaction_rejectsBlankDescription() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(100, "  ", "Misc"));
    }

    @Test
    @DisplayName("Transaction rejects blank category")
    void transaction_rejectsBlankCategory() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(100, "Coffee", ""));
    }

    @Test
    @DisplayName("Transaction.toString() includes amount and description")
    void transaction_toStringContainsData() {
        Transaction tx = new Transaction(1500.0, "Hotel stay", "Accommodation");
        assertTrue(tx.toString().contains("1500"));
        assertTrue(tx.toString().contains("Hotel stay"));
    }
}
