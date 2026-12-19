package SalleDeSport.model;

public class Reservation {

    private int id;
    private final int memberId;
    private final int courseId;
    private final double price;
    private final TimePeriod timePeriod;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ReservationState state;

    /** A new reservation always starts in the PENDING state. */
    public Reservation(int memberId, int courseId, double price, TimePeriod timePeriod, LocalDateTime createdAt) {
        this(0, memberId, courseId, price, timePeriod, ReservationStatus.PENDING, createdAt, createdAt);
    }

    /** Constructor used when a reservation is loaded from the database. */
    public Reservation(int id, int memberId, int courseId, double price, TimePeriod timePeriod,
                       ReservationStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.memberId = memberId;
        this.courseId = courseId;
        this.price = price;
        this.timePeriod = Objects.requireNonNull(timePeriod);
        this.state = ReservationStates.of(status);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Confirms the reservation; the current state decides whether it is allowed. */
    public void confirm(LocalDateTime when) {
        state = state.confirm();
        updatedAt = when;
    }

    /** Cancels the reservation; the current state decides whether it is allowed. */
    public void cancel(LocalDateTime when) {
        state = state.cancel();
        updatedAt = when;
    }

    /** True while the reservation holds a place in the course (only when confirmed). */
    public boolean occupiesPlace() {
        return state.occupiesPlace();
    }

    public ReservationStatus getStatus() {
        return state.getStatus();
    }

    public ReservationState getState() {
        return state;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getCourseId() {
        return courseId;
    }

    public double getPrice() {
        return price;
    }

    public TimePeriod getTimePeriod() {
        return timePeriod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Reservation{id=" + id + ", member=" + memberId + ", course=" + courseId
                + ", status=" + getStatus() + ", price=" + price + "}";
    }
}

