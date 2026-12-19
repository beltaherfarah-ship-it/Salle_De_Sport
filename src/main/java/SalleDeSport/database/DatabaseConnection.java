package SalleDeSport.database;

public class DatabaseConnection implements ConnectionProvider {

    private final String url;

    public DatabaseConnection(Path databaseFile) {
        this.url = "jdbc:sqlite:" + databaseFile.toAbsolutePath();
    }

    @Override
    public Connection getConnection() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setBusyTimeout(5000);
        return DriverManager.getConnection(url, config.toProperties());
    }

    public String getUrl() {
        return url;
    }
}

