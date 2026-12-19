package com.gym.repository;

import com.gym.database.DatabaseConnection;
import com.gym.database.DatabaseInitializer;
import com.gym.database.SqlExecutor;
import com.gym.exception.DataAccessException;
import com.gym.interfaces.ConnectionProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Database creation on first launch, sample data and integrity constraints.
 */
class DatabaseInitializerIntegrationTest {

    @TempDir
    Path folder;

    private ConnectionProvider provider;
    private DatabaseInitializer initializer;
    private SqlExecutor sql;

    @BeforeEach
    void setUp() {
        provider = new DatabaseConnection(folder.resolve("gym.db"));
        initializer = new DatabaseInitializer(provider);
        sql = new SqlExecutor(provider);
    }

    private int count(String query) {
        return sql.queryOne(query, rs -> rs.getInt(1)).orElseThrow();
    }

    @Test
    void firstLaunchCreatesTheFiveTablesAndSampleData() {
        assertTrue(initializer.initialize(true));

        List<String> tables = sql.query("SELECT name FROM sqlite_master WHERE type = 'table' "
                + "AND name NOT LIKE 'sqlite_%' ORDER BY name", rs -> rs.getString(1));
        assertEquals(List.of("courses", "members", "memberships", "notifications", "reservations"), tables);
        assertEquals(6, count("SELECT COUNT(*) FROM members"));
        assertEquals(6, count("SELECT COUNT(*) FROM courses"));
        assertTrue(count("SELECT COUNT(*) FROM reservations") > 0);
    }

    @Test
    void secondLaunchDoesNotDuplicateData() {
        assertTrue(initializer.initialize(true));
        assertFalse(initializer.initialize(true));
        assertEquals(6, count("SELECT COUNT(*) FROM members"));
    }

    @Test
    void sampleCapacitiesAreConsistentWithConfirmedReservations() {
        initializer.initialize(true);
        int inconsistent = count("""
                SELECT COUNT(*) FROM courses c
                WHERE c.available_places <> c.max_capacity
                      - (SELECT COUNT(*) FROM reservations r WHERE r.course_id = c.id AND r.status = 'CONFIRMED')""");
        assertEquals(0, inconsistent);
    }

    @Test
    void foreignKeysAreEnforced() {
        initializer.initialize(false);
        assertThrows(DataAccessException.class, () -> sql.update(
                "INSERT INTO reservations (member_id, course_id, status, price, time_period, created_at, updated_at) "
                        + "VALUES (99, 99, 'PENDING', 5, 'PEAK', '2026-01-01 10:00:00', '2026-01-01 10:00:00')"));
    }

    @Test
    void checkConstraintsAreEnforced() {
        initializer.initialize(false);
        assertThrows(DataAccessException.class, () -> sql.update(
                "INSERT INTO courses (name, coach, course_date, start_time, end_time, max_capacity, available_places) "
                        + "VALUES ('Bad', 'Coach', '2026-01-01', '10:00', '09:00', 10, 10)"));
        assertThrows(DataAccessException.class, () -> sql.update(
                "INSERT INTO courses (name, coach, course_date, start_time, end_time, max_capacity, available_places) "
                        + "VALUES ('Bad', 'Coach', '2026-01-01', '10:00', '11:00', 10, 11)"));
    }

    @Test
    void transactionIsRolledBackOnError() {
        initializer.initialize(false);
        assertThrows(IllegalStateException.class, () -> sql.inTransaction(connection -> {
            sql.insertIn(connection, "INSERT INTO members (first_name, last_name, email, phone, membership_type, "
                    + "registration_date, status) VALUES ('A', 'B', 'a@b.com', '0612345678', 'STUDENT', '2026-01-01', 'ACTIVE')");
            throw new IllegalStateException("boom");
        }));
        assertEquals(0, count("SELECT COUNT(*) FROM members"));
    }
}
