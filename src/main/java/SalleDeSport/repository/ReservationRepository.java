package SalleDeSport.repository;


public interface ReservationRepository {

    Reservation save(Reservation reservation);

    Optional<Reservation> findById(int id);

    List<Reservation> findByCourseId(int courseId);

    /** True when the member already has a PENDING or CONFIRMED reservation for the course. */
    boolean existsActive(int memberId, int courseId);

    int countActiveByMemberId(int memberId);

    int countActiveByCourseId(int courseId);

    /**
     * Saves the new status of the reservation and changes the available places of its
     * course in ONE transaction. A negative delta takes places, a positive one releases them.
     *
     * @throws com.gym.exception.BusinessRuleException if the capacity would become invalid
     *                                                 (the transaction is then rolled back)
     */
    void updateStatusAndCapacity(Reservation reservation, int placesDelta);

    List<ReservationDetails> findAllDetails();

    List<ReservationDetails> findActiveDetails();

    List<ReservationDetails> findDetailsByMemberId(int memberId);
}

