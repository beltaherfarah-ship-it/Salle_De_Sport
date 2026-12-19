package SalleDeSport.repository;

public class SqliteNotificationRepository implements NotificationRepository {

    private static final String COLUMNS = "id, member_id, channel, event_type, recipient, message, created_at";

    private final SqlExecutor sql;

    public SqliteNotificationRepository(SqlExecutor sql) {
        this.sql = sql;
    }

    @Override
    public Notification record(Notification n) {
        int id = sql.insert("""
                        INSERT INTO notifications (member_id, channel, event_type, recipient, message, created_at)
                        VALUES (?, ?, ?, ?, ?, ?)""",
                n.memberId(), n.channel(), n.event(), n.recipient(), n.message(), n.createdAt());
        return n.withId(id);
    }

    @Override
    public List<Notification> findAll() {
        return sql.query("SELECT " + COLUMNS + " FROM notifications ORDER BY created_at DESC, id DESC",
                SqliteNotificationRepository::map);
    }

    @Override
    public List<Notification> findByMemberId(int memberId) {
        return sql.query("SELECT " + COLUMNS + " FROM notifications WHERE member_id = ? ORDER BY created_at DESC, id DESC",
                SqliteNotificationRepository::map, memberId);
    }

    private static Notification map(ResultSet rs) throws SQLException {
        int memberId = rs.getInt("member_id");
        Integer member = rs.wasNull() ? null : memberId;
        return new Notification(
                rs.getInt("id"),
                member,
                NotificationChannel.valueOf(rs.getString("channel")),
                NotificationEvent.valueOf(rs.getString("event_type")),
                rs.getString("recipient"),
                rs.getString("message"),
                DateTimeUtils.parseDateTime(rs.getString("created_at")));
    }
}

