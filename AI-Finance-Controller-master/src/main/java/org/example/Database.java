package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access layer for the local SQLite finance database.
 * All public methods are thread-safe in the sense that each call
 * opens its own JDBC connection and closes it when done.
 */
public class Database {

    /** Default database URL — points to finance.db in the working directory. */
    private static String url = "jdbc:sqlite:finance.db";

    /**
     * Override the database URL.
     * <p><b>Intended for unit tests only.</b> Do not call in production code.</p>
     *
     * @param testUrl JDBC URL to use, e.g. {@code "jdbc:sqlite:/tmp/test.db"}
     */
    static void setUrl(String testUrl) {
        url = testUrl;
    }

    // ── DDL ──────────────────────────────────────────────────────────────────

    /**
     * Creates the {@code transactions} table if it does not already exist.
     * Safe to call on every application startup.
     */
    public static void createTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount         REAL    NOT NULL,
                    description    TEXT    NOT NULL,
                    input_category TEXT    NOT NULL,
                    ai_response    TEXT,
                    created_at     TEXT    DEFAULT (datetime('now'))
                )
                """;
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Inserts a transaction record and its AI-generated assessment.
     *
     * @param amount      transaction amount
     * @param description human-readable description
     * @param category    category as supplied by the user
     * @param aiResponse  raw JSON response from the AI model
     */
    public static void saveTransaction(double amount, String description,
                                       String category, String aiResponse) throws SQLException {
        String sql = """
                INSERT INTO transactions (amount, description, input_category, ai_response)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, amount);
            stmt.setString(2, description);
            stmt.setString(3, category);
            stmt.setString(4, aiResponse);
            stmt.executeUpdate();
        }
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    /**
     * Returns all transactions ordered by most recent first.
     * Each element is a {@code String[]} with:
     * {@code [id, amount, description, input_category, ai_response, created_at]}.
     */
    public static List<String[]> getAllTransactions() throws SQLException {
        String sql = """
                SELECT id, amount, description, input_category, ai_response, created_at
                FROM transactions
                ORDER BY id DESC
                """;
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("id"),
                        rs.getString("amount"),
                        rs.getString("description"),
                        rs.getString("input_category"),
                        rs.getString("ai_response"),
                        rs.getString("created_at")
                });
            }
        }
        return rows;
    }

    /**
     * Pretty-prints the full transaction history to stdout.
     * Prints a message if no transactions exist.
     */
    public static void printHistory() throws SQLException {
        List<String[]> rows = getAllTransactions();
        if (rows.isEmpty()) {
            System.out.println("  (no transactions recorded yet)");
            return;
        }
        System.out.println();
        System.out.println("╔══ Transaction History ══════════════════════════════════════╗");
        System.out.printf("  %-4s │ %-10s │ %-22s │ %-12s │ %s%n",
                "ID", "Amount (₹)", "Description", "Category", "Recorded At");
        System.out.println("  ─────┼────────────┼────────────────────────┼──────────────┼──────────────────────");
        for (String[] row : rows) {
            System.out.printf("  %-4s │ %-10s │ %-22s │ %-12s │ %s%n",
                    row[0], row[1], truncate(row[2], 22), truncate(row[3], 12), row[5]);
        }
        System.out.println("╚═════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    /**
     * Deletes the transaction with the given primary key.
     *
     * @param id the transaction ID
     * @return {@code true} if a row was deleted, {@code false} if no match was found
     */
    public static boolean deleteTransaction(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
