package SalleDeSport.repository;


public interface MemberRepository {

    /** Inserts a new member and returns it with its generated id. */
    Member save(Member member);

    void update(Member member);

    boolean deleteById(int id);

    Optional<Member> findById(int id);

    List<Member> findAll();

    /** Case-insensitive search on first name, last name or full name. */
    List<Member> findByName(String fragment);

    Optional<Member> findByEmail(String email);
}

