package SalleDeSport.database;

public class SqlExecutor {

    /** Converts the current row of a ResultSet into an object. */
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Work executed inside a transaction, on a single connection. */
    @FunctionalInterface
    public interface TransactionWork<T> {
        T execute(Connection connection) throws SQLException;
    }

    private final ConnectionProvider connectionProvider;

    public SqlExecutor(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider);
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection connection = connectionProvider.getConnection()) {
            return queryIn(connection, sql, mapper, params);
        } catch (SQLException e) {
            throw new DataAccessException("Query failed: " + e.getMessage(), e);
        }
    }

    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        return query(sql, mapper, params).stream().findFirst();
    }

    public int update(String sql, Object... params) {
        try (Connection connection = connectionProvider.getConnection()) {
            return updateIn(connection, sql, params);
        } catch (SQLException e) {
            throw new DataAccessException("Update failed: " + e.getMessage(), e);
        }
    }

    /** Executes an INSERT and returns the generated id. */
    public int insert(String sql, Object... params) {
        try (Connection connection = connectionProvider.getConnection()) {
            return insertIn(connection, sql, params);
        } catch (SQLException e) {
            throw new DataAccessException("Insert failed: " + e.getMessage(), e);
        }
    }

    /**
     * Runs several statements as one atomic unit: either everything is committed,
     * or everything is rolled back (also when a business exception is thrown).
     */
    public <T> T inTransaction(TransactionWork<T> work) {
        try (Connection connection = connectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Transaction failed and was rolled back: " + e.getMessage(), e);
        }
    }

    // ---- connection-scoped operations (used inside transactions) ----

    public <T> List<T> queryIn(Connection connection, String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
                return results;
            }
        }
    }

    public int updateIn(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        }
    }

    public int insertIn(Connection connection, String sql, Object... params) throws SQLException {
        updateIn(connection, sql, params);
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Binds parameters, converting Java types to the formats stored in SQLite. */
    private static void bind(PreparedStatement statement, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            int index = i + 1;
            if (value == null) {
                statement.setNull(index, Types.NULL);
            } else if (value instanceof LocalDate date) {
                statement.setString(index, DateTimeUtils.format(date));
            } else if (value instanceof LocalTime time) {
                statement.setString(index, DateTimeUtils.format(time));
            } else if (value instanceof LocalDateTime dateTime) {
                statement.setString(index, DateTimeUtils.format(dateTime));
            } else if (value instanceof Enum<?> enumValue) {
                statement.setString(index, enumValue.name());
            } else if (value instanceof Boolean bool) {
                statement.setInt(index, bool ? 1 : 0);
            } else {
                statement.setObject(index, value);
            }
        }
    }
}

