package org.example;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Jackson-mapped POJO that represents the structured JSON assessment
 * returned by the OpenAI model for a given financial transaction.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AIAssessment {

    @JsonProperty("category")
    private String category;

    @JsonProperty("misclassified")
    private boolean misclassified;

    @JsonProperty("missing_documentation")
    private String missingDocumentation;

    @JsonProperty("anomaly")
    private boolean anomaly;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("confidence")
    private double confidence;

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getCategory()            { return category; }
    public boolean isMisclassified()       { return misclassified; }
    public String getMissingDocumentation(){ return missingDocumentation; }
    public boolean isAnomaly()             { return anomaly; }
    public String getReason()              { return reason; }
    public double getConfidence()          { return confidence; }

    // ── Setters (required by Jackson) ─────────────────────────────────────

    public void setCategory(String category)                        { this.category = category; }
    public void setMisclassified(boolean misclassified)             { this.misclassified = misclassified; }
    public void setMissingDocumentation(String missingDocumentation){ this.missingDocumentation = missingDocumentation; }
    public void setAnomaly(boolean anomaly)                         { this.anomaly = anomaly; }
    public void setReason(String reason)                            { this.reason = reason; }
    public void setConfidence(double confidence)                    { this.confidence = confidence; }

    @Override
    public String toString() {
        return String.format("""

                ┌─ AI Assessment ─────────────────────────────────────────
                │  Category           : %s
                │  Misclassified      : %s
                │  Missing Docs       : %s
                │  Anomaly Detected   : %s
                │  Confidence         : %.0f%%
                │  Reason             : %s
                └─────────────────────────────────────────────────────────""",
                category,
                misclassified  ? "⚠  YES" : "✓  No",
                missingDocumentation,
                anomaly        ? "⚠  YES" : "✓  No",
                confidence * 100,
                reason);
    }
}
