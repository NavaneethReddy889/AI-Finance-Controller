package org.example;

/**
 * Immutable value object representing a single financial transaction
 * submitted for AI-based compliance analysis.
 */
public record Transaction(double amount, String description, String category) {

    /** Compact validation on construction. */
    public Transaction {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Transaction description must not be blank.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Transaction category must not be blank.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Transaction amount must not be negative.");
        }
    }

    @Override
    public String toString() {
        return String.format("Transaction{amount=₹%.2f, description='%s', category='%s'}",
                amount, description, category);
    }
}
