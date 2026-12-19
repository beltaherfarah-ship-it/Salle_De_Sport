package SalleDeSport.model;

public class Member {

    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private MembershipType membershipType;
    private LocalDate registrationDate;
    private MemberStatus status;

    /** Constructor used for a new (not yet saved) member. */
    public Member(String firstName, String lastName, String email, String phone,
                  MembershipType membershipType, LocalDate registrationDate, MemberStatus status) {
        this(0, firstName, lastName, email, phone, membershipType, registrationDate, status);
    }

    /** Constructor used when a member is loaded from the database. */
    public Member(int id, String firstName, String lastName, String email, String phone,
                  MembershipType membershipType, LocalDate registrationDate, MemberStatus status) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.membershipType = membershipType;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    /** Returns a copy, so that callers can prepare modifications without altering the original. */
    public Member copy() {
        return new Member(id, firstName, lastName, email, phone, membershipType, registrationDate, status);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isActive() {
        return status == MemberStatus.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Member{id=" + id + ", name='" + getFullName() + "', email='" + email + "', type="
                + membershipType + ", status=" + status + "}";
    }
}

