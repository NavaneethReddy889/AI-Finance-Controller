package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Database {

    private static final String URL = "jdbc:sqlite:finance.db";

    public static void createTable() throws SQLException {

        String sql = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount REAL,
                    description TEXT,
                    input_category TEXT,
                    ai_response TEXT
                )
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.executeUpdate();
        }
    }

    public static void saveTransaction(
            double amount,
            String description,
            String category,
            String aiResponse) throws SQLException {

        String sql = """
                INSERT INTO transactions
                (amount, description, input_category, ai_response)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, amount);
            statement.setString(2, description);
            statement.setString(3, category);
            statement.setString(4, aiResponse);

            statement.executeUpdate();
        }
    }
}