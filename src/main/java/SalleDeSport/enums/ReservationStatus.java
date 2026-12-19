package SalleDeSport.enums;


public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED;

    /** A reservation is "active" while it has not been cancelled. */
    public boolean isActive() {
        return this != CANCELLED;
    }
}
