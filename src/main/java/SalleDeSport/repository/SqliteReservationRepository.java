package SalleDeSport.repository;

public class SqliteReservationRepository implements ReservationRepository {

    private static final String COLUMNS =
            "id, member_id, course_id, status, price, time_period, created_at, updated_at";

    private static final String DETAILS_SELECT = """
            SELECT r.id AS reservation_id, m.id AS member_id, m.first_name || ' ' || m.last_name AS member_name,
                   c.id AS course_id, c.name AS course_name, c.course_date, c.start_time,
                   r.status, r.price, r.time_period, r.created_at
            FROM reservations r
            JOIN members m ON m.id = r.member_id
            JOIN courses c ON c.id = r.course_id
            """;

    private final SqlExecutor sql;

    public SqliteReservationRepository(SqlExecutor sql) {
        this.sql = sql;
    }

    @Override
    public Reservation save(Reservation r) {
        int id = sql.insert("""
                        INSERT INTO reservations (member_id, course_id, status, price, time_period, created_at, updated_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?)""",
                r.getMemberId(), r.getCourseId(), r.getStatus(), r.getPrice(), r.getTimePeriod(),
                r.getCreatedAt(), r.getUpdatedAt());
        r.setId(id);
        return r;
    }

    @Override
    public Optional<Reservation> findById(int id) {
        return sql.queryOne("SELECT " + COLUMNS + " FROM reservations WHERE id = ?",
                SqliteReservationRepository::map, id);
    }

    @Override
    public List<Reservation> findByCourseId(int courseId) {
        return sql.query("SELECT " + COLUMNS + " FROM reservations WHERE course_id = ? ORDER BY id",
                SqliteReservationRepository::map, courseId);
    }

    @Override
    public boolean existsActive(int memberId, int courseId) {
        return count("SELECT COUNT(*) FROM reservations WHERE member_id = ? AND course_id = ? "
                + "AND status IN ('PENDING', 'CONFIRMED')", memberId, courseId) > 0;
    }

    @Override
    public int countActiveByMemberId(int memberId) {
        return count("SELECT COUNT(*) FROM reservations WHERE member_id = ? AND status IN ('PENDING', 'CONFIRMED')",
                memberId);
    }

    @Override
    public int countActiveByCourseId(int courseId) {
        return count("SELECT COUNT(*) FROM reservations WHERE course_id = ? AND status IN ('PENDING', 'CONFIRMED')",
                courseId);
    }

    @Override
    public void updateStatusAndCapacity(Reservation r, int placesDelta) {
        sql.inTransaction(connection -> {
            if (placesDelta != 0) {
                // The WHERE clause guarantees 0 <= available_places <= max_capacity
                int updated = sql.updateIn(connection, """
                                UPDATE courses SET available_places = available_places + ?
                                WHERE id = ? AND available_places + ? >= 0 AND available_places + ? <= max_capacity""",
                        placesDelta, r.getCourseId(), placesDelta, placesDelta);
                if (updated == 0) {
                    throw new BusinessRuleException("The course is full: no place available.");
                }
            }
            sql.updateIn(connection, "UPDATE reservations SET status = ?, updated_at = ? WHERE id = ?",
                    r.getStatus(), r.getUpdatedAt(), r.getId());
            return null;
        });
    }

    @Override
    public List<ReservationDetails> findAllDetails() {
        return sql.query(DETAILS_SELECT + " ORDER BY c.course_date, c.start_time, r.id",
                SqliteReservationRepository::mapDetails);
    }

    @Override
    public List<ReservationDetails> findActiveDetails() {
        return sql.query(DETAILS_SELECT + " WHERE r.status IN ('PENDING', 'CONFIRMED') "
                + "ORDER BY c.course_date, c.start_time, r.id", SqliteReservationRepository::mapDetails);
    }

    @Override
    public List<ReservationDetails> findDetailsByMemberId(int memberId) {
        return sql.query(DETAILS_SELECT + " WHERE r.member_id = ? ORDER BY r.created_at DESC, r.id DESC",
                SqliteReservationRepository::mapDetails, memberId);
    }

    private int count(String query, Object... params) {
        return sql.queryOne(query, rs -> rs.getInt(1), params).orElse(0);
    }

    private static Reservation map(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getInt("course_id"),
                rs.getDouble("price"),
                TimePeriod.valueOf(rs.getString("time_period")),
                ReservationStatus.valueOf(rs.getString("status")),
                DateTimeUtils.parseDateTime(rs.getString("created_at")),
                DateTimeUtils.parseDateTime(rs.getString("updated_at")));
    }

    private static ReservationDetails mapDetails(ResultSet rs) throws SQLException {
        return new ReservationDetails(
                rs.getInt("reservation_id"),
                rs.getInt("member_id"),
                rs.getString("member_name"),
                rs.getInt("course_id"),
                rs.getString("course_name"),
                DateTimeUtils.parseDate(rs.getString("course_date")),
                DateTimeUtils.parseTime(rs.getString("start_time")),
                ReservationStatus.valueOf(rs.getString("status")),
                rs.getDouble("price"),
                TimePeriod.valueOf(rs.getString("time_period")),
                DateTimeUtils.parseDateTime(rs.getString("created_at")));
    }
}
