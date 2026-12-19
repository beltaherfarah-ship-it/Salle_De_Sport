package SalleDeSport.repository;

public class SqliteMembershipRepository implements MembershipRepository {

    static final String BENEFIT_SEPARATOR = " | ";

    private static final String COLUMNS = "id, member_id, type, description, monthly_price, duration_months, "
            + "benefits, start_date, end_date, active";

    private final SqlExecutor sql;

    public SqliteMembershipRepository(SqlExecutor sql) {
        this.sql = sql;
    }

    @Override
    public MembershipSubscription subscribe(MembershipSubscription s) {
        int id = sql.inTransaction(connection -> {
            sql.updateIn(connection, "UPDATE memberships SET active = 0 WHERE member_id = ? AND active = 1",
                    s.getMemberId());
            int newId = sql.insertIn(connection, """
                            INSERT INTO memberships (member_id, type, description, monthly_price, duration_months,
                                                     benefits, start_date, end_date, active)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)""",
                    s.getMemberId(), s.getType(), s.getDescription(), s.getMonthlyPrice(), s.getDurationMonths(),
                    String.join(BENEFIT_SEPARATOR, s.getBenefits()), s.getStartDate(), s.getEndDate());
            sql.updateIn(connection, "UPDATE members SET membership_type = ? WHERE id = ?",
                    s.getType(), s.getMemberId());
            return newId;
        });
        s.setId(id);
        return s;
    }

    @Override
    public Optional<MembershipSubscription> findActiveByMemberId(int memberId) {
        return sql.queryOne("SELECT " + COLUMNS + " FROM memberships WHERE member_id = ? AND active = 1",
                SqliteMembershipRepository::map, memberId);
    }

    @Override
    public List<MembershipSubscription> findByMemberId(int memberId) {
        return sql.query("SELECT " + COLUMNS + " FROM memberships WHERE member_id = ? ORDER BY start_date DESC, id DESC",
                SqliteMembershipRepository::map, memberId);
    }

    private static MembershipSubscription map(ResultSet rs) throws SQLException {
        List<String> benefits = Arrays.stream(rs.getString("benefits").split(" \\| "))
                .map(String::trim)
                .filter(b -> !b.isEmpty())
                .toList();
        return new MembershipSubscription(
                rs.getInt("id"),
                rs.getInt("member_id"),
                MembershipType.valueOf(rs.getString("type")),
                rs.getString("description"),
                rs.getDouble("monthly_price"),
                rs.getInt("duration_months"),
                benefits,
                DateTimeUtils.parseDate(rs.getString("start_date")),
                DateTimeUtils.parseDate(rs.getString("end_date")),
                rs.getInt("active") == 1);
    }
}
