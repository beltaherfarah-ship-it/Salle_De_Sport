package SalleDeSport.database;

public class DatabaseInitializer {

    public static final String SCHEMA_SCRIPT = "/sql/schema.sql";
    public static final String DATA_SCRIPT = "/sql/data.sql";

    private final ConnectionProvider connectionProvider;

    public DatabaseInitializer(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    /**
     * @param loadSampleData true to insert the demo data when the database is empty
     * @return true when sample data has been inserted
     */
    public boolean initialize(boolean loadSampleData) {
        runScript(SCHEMA_SCRIPT);
        if (loadSampleData && isEmpty()) {
            runScript(DATA_SCRIPT);
            return true;
        }
        return false;
    }

    boolean isEmpty() {
        try (Connection connection = connectionProvider.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM members")) {
            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot check database content", e);
        }
    }

    /** Executes every statement of a classpath SQL script inside one transaction. */
    void runScript(String resource) {
        List<String> statements = parseStatements(readResource(resource));
        try (Connection connection = connectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                for (String sql : statements) {
                    statement.execute(sql);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error while executing " + resource + ": " + e.getMessage(), e);
        }
    }

    static List<String> parseStatements(String script) {
        String withoutComments = script.lines()
                .filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));
        return Arrays.stream(withoutComments.split(";"))
                .map(String::trim)
                .filter(sql -> !sql.isEmpty())
                .toList();
    }

    /**
     * Reads a script from the classpath. If the IDE did not copy the resources (project not
     * imported as a Maven project), the script is read from the source folder instead.
     */
    static String readResource(String resource) {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            for (Path candidate : SOURCE_FOLDERS) {
                Path file = candidate.resolve(resource.substring(1));
                if (Files.isRegularFile(file)) {
                    return Files.readString(file, StandardCharsets.UTF_8);
                }
            }
            throw new DataAccessException("SQL script not found: " + resource
                    + ". Open the folder containing pom.xml in IntelliJ (File > Open) so that Maven copies"
                    + " src/main/resources to the classpath.", null);
        } catch (IOException e) {
            throw new DataAccessException("Cannot read SQL script " + resource, e);
        }
    }

    /** Fallback locations, relative to the working directory. */
    private static final List<Path> SOURCE_FOLDERS = List.of(
            Path.of("src", "main", "resources"),
            Path.of("GymManagementSystem", "src", "main", "resources"));
}
