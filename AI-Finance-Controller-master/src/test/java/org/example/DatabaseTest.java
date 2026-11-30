package org.example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Database}.
 *
 * <p>Each test runs against a fresh temporary SQLite file so tests are
 * fully isolated and leave no artefacts behind.
 */
class DatabaseTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        Path dbFile = tempDir.resolve("test.db");
        Database.setUrl("jdbc:sqlite:" + dbFile.toAbsolutePath());
        Database.createTable();
    }

    // ── createTable ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("createTable() is idempotent — calling it twice does not throw")
    void createTable_isIdempotent() {
        assertDoesNotThrow(() -> Database.createTable());
    }

    // ── saveTransaction ───────────────────────────────────────────────────────

    @Test
    @DisplayName("saveTransaction() persists a record retrievable via getAllTransactions()")
    void saveTransaction_persistsRecord() throws Exception {
        Database.saveTransaction(1500.0, "Uber ride", "Transport", "{\"category\":\"Transport\"}");

        List<String[]> rows = Database.getAllTransactions();

        assertEquals(1, rows.size());
        assertEquals("1500.0", rows.get(0)[1], "amount mismatch");
        assertEquals("Uber ride", rows.get(0)[2], "description mismatch");
        assertEquals("Transport", rows.get(0)[3], "category mismatch");
        assertEquals("{\"category\":\"Transport\"}", rows.get(0)[4], "ai_response mismatch");
    }

    @Test
    @DisplayName("saveTransaction() assigns a non-null created_at timestamp")
    void saveTransaction_setsCreatedAt() throws Exception {
        Database.saveTransaction(200.0, "Coffee", "Food", "{}");

        String createdAt = Database.getAllTransactions().get(0)[5];
        assertNotNull(createdAt, "created_at should not be null");
        assertFalse(createdAt.isBlank(), "created_at should not be blank");
    }

    // ── getAllTransactions ─────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllTransactions() returns empty list when no records exist")
    void getAllTransactions_emptyWhenNoRecords() throws Exception {
        List<String[]> rows = Database.getAllTransactions();
        assertTrue(rows.isEmpty());
    }

    @Test
    @DisplayName("getAllTransactions() returns records in descending ID order (most recent first)")
    void getAllTransactions_descendingOrder() throws Exception {
        Database.saveTransaction(100, "Coffee", "Food", "{}");
        Database.saveTransaction(200, "Taxi",   "Transport", "{}");

        List<String[]> rows = Database.getAllTransactions();

        assertEquals(2, rows.size());
        assertEquals("Taxi",   rows.get(0)[2], "first row should be most recent");
        assertEquals("Coffee", rows.get(1)[2]);
    }

    @Test
    @DisplayName("getAllTransactions() returns all rows when multiple records exist")
    void getAllTransactions_returnsAll() throws Exception {
        for (int i = 1; i <= 5; i++) {
            Database.saveTransaction(i * 100.0, "Item " + i, "Misc", "{}");
        }
        assertEquals(5, Database.getAllTransactions().size());
    }

    // ── deleteTransaction ─────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteTransaction() removes the record and returns true")
    void deleteTransaction_removesRecord() throws Exception {
        Database.saveTransaction(500.0, "Hotel", "Accommodation", "{}");

        List<String[]> before = Database.getAllTransactions();
        assertEquals(1, before.size());

        int id = Integer.parseInt(before.get(0)[0]);
        boolean deleted = Database.deleteTransaction(id);

        assertTrue(deleted, "should return true when a row is deleted");
        assertTrue(Database.getAllTransactions().isEmpty(), "table should be empty after deletion");
    }

    @Test
    @DisplayName("deleteTransaction() returns false for a non-existent ID")
    void deleteTransaction_returnsFalseForMissingId() throws Exception {
        boolean result = Database.deleteTransaction(99999);
        assertFalse(result);
    }
}
