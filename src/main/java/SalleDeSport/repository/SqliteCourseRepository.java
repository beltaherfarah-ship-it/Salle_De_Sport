package SalleDeSport.repository;

public class SqliteCourseRepository implements CourseRepository {

    private static final String COLUMNS = "id, name, description, coach, course_date, start_time, end_time, "
            + "max_capacity, available_places";
    private static final String ORDER = " ORDER BY course_date, start_time, id";

    private final SqlExecutor sql;

    public SqliteCourseRepository(SqlExecutor sql) {
        this.sql = sql;
    }

    @Override
    public Course save(Course course) {
        int id = sql.insert("""
                        INSERT INTO courses (name, description, coach, course_date, start_time, end_time,
                                             max_capacity, available_places)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                course.getName(), course.getDescription(), course.getCoach(), course.getDate(),
                course.getStartTime(), course.getEndTime(), course.getMaxCapacity(), course.getAvailablePlaces());
        course.setId(id);
        return course;
    }

    @Override
    public void update(Course course) {
        sql.update("""
                        UPDATE courses SET name = ?, description = ?, coach = ?, course_date = ?, start_time = ?,
                               end_time = ?, max_capacity = ?, available_places = ?
                        WHERE id = ?""",
                course.getName(), course.getDescription(), course.getCoach(), course.getDate(),
                course.getStartTime(), course.getEndTime(), course.getMaxCapacity(), course.getAvailablePlaces(),
                course.getId());
    }

    @Override
    public boolean deleteById(int id) {
        return sql.update("DELETE FROM courses WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Course> findById(int id) {
        return sql.queryOne("SELECT " + COLUMNS + " FROM courses WHERE id = ?", SqliteCourseRepository::map, id);
    }

    @Override
    public List<Course> findAll() {
        return sql.query("SELECT " + COLUMNS + " FROM courses" + ORDER, SqliteCourseRepository::map);
    }

    @Override
    public List<Course> search(String keyword) {
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return sql.query("SELECT " + COLUMNS + " FROM courses WHERE lower(name) LIKE ? OR lower(coach) LIKE ? "
                + "OR lower(description) LIKE ?" + ORDER, SqliteCourseRepository::map, pattern, pattern, pattern);
    }

    @Override
    public List<Course> findAvailableFrom(LocalDate date) {
        return sql.query("SELECT " + COLUMNS + " FROM courses WHERE available_places > 0 AND course_date >= ?" + ORDER,
                SqliteCourseRepository::map, date);
    }

    @Override
    public List<Course> findByCoachAndDate(String coach, LocalDate date) {
        return sql.query("SELECT " + COLUMNS + " FROM courses WHERE lower(coach) = lower(?) AND course_date = ?" + ORDER,
                SqliteCourseRepository::map, coach.trim(), date);
    }

    private static Course map(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("coach"),
                DateTimeUtils.parseDate(rs.getString("course_date")),
                DateTimeUtils.parseTime(rs.getString("start_time")),
                DateTimeUtils.parseTime(rs.getString("end_time")),
                rs.getInt("max_capacity"),
                rs.getInt("available_places"));
    }
}

