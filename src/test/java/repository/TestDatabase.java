package com.gym.repository;

import com.gym.database.DatabaseConnection;
import com.gym.database.DatabaseInitializer;
import com.gym.database.SqlExecutor;
import com.gym.interfaces.ConnectionProvider;

import java.nio.file.Path;

/**
 * Creates an isolated SQLite database (a new file in a JUnit temporary folder) for each test.
 */
public final class TestDatabase {

    private TestDatabase() {
    }

    public static ConnectionProvider emptyDatabase(Path folder) {
        ConnectionProvider provider = new DatabaseConnection(folder.resolve("test-gym.db"));
        new DatabaseInitializer(provider).initialize(false);
        return provider;
    }

    public static SqlExecutor executor(Path folder) {
        return new SqlExecutor(emptyDatabase(folder));
    }
}
