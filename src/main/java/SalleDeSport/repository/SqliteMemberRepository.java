package SalleDeSport.repository;

public class SqliteMemberRepository implements MemberRepository {

    private static final String COLUMNS =
            "id, first_name, last_name, email, phone, membership_type, registration_date, status";

    private final SqlExecutor sql;

    public SqliteMemberRepository(SqlExecutor sql) {
        this.sql = sql;
    }

    @Override
    public Member save(Member member) {
        int id = sql.insert("""
                        INSERT INTO members (first_name, last_name, email, phone, membership_type, registration_date, status)
                        VALUES (?, ?, ?, ?, ?, ?, ?)""",
                member.getFirstName(), member.getLastName(), member.getEmail(), member.getPhone(),
                member.getMembershipType(), member.getRegistrationDate(), member.getStatus());
        member.setId(id);
        return member;
    }

    @Override
    public void update(Member member) {
        sql.update("""
                        UPDATE members SET first_name = ?, last_name = ?, email = ?, phone = ?,
                               membership_type = ?, status = ?
                        WHERE id = ?""",
                member.getFirstName(), member.getLastName(), member.getEmail(), member.getPhone(),
                member.getMembershipType(), member.getStatus(), member.getId());
    }

    @Override
    public boolean deleteById(int id) {
        return sql.update("DELETE FROM members WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Member> findById(int id) {
        return sql.queryOne("SELECT " + COLUMNS + " FROM members WHERE id = ?", SqliteMemberRepository::map, id);
    }

    @Override
    public List<Member> findAll() {
        return sql.query("SELECT " + COLUMNS + " FROM members ORDER BY id", SqliteMemberRepository::map);
    }

    @Override
    public List<Member> findByName(String fragment) {
        String pattern = "%" + fragment.trim().toLowerCase() + "%";
        return sql.query("SELECT " + COLUMNS + " FROM members "
                        + "WHERE lower(first_name) LIKE ? OR lower(last_name) LIKE ? "
                        + "OR lower(first_name || ' ' || last_name) LIKE ? ORDER BY last_name, first_name",
                SqliteMemberRepository::map, pattern, pattern, pattern);
    }

    @Override
    public Optional<Member> findByEmail(String email) {
        return sql.queryOne("SELECT " + COLUMNS + " FROM members WHERE lower(email) = lower(?)",
                SqliteMemberRepository::map, email.trim());
    }

    private static Member map(ResultSet rs) throws SQLException {
        return new Member(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phone"),
                MembershipType.valueOf(rs.getString("membership_type")),
                DateTimeUtils.parseDate(rs.getString("registration_date")),
                MemberStatus.valueOf(rs.getString("status")));
    }
}

