package SalleDeSport.repository;

public interface MembershipRepository {

    /**
     * Atomically (one transaction): deactivates the current membership of the member,
     * inserts the new one and updates the membership type of the member.
     */
    MembershipSubscription subscribe(MembershipSubscription subscription);

    Optional<MembershipSubscription> findActiveByMemberId(int memberId);

    List<MembershipSubscription> findByMemberId(int memberId);
}

