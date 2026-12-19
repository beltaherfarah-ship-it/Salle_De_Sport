package SalleDeSport.state;


public interface ReservationState {

    ReservationStatus getStatus();

    ReservationState confirm();

    ReservationState cancel();

    /** True when a reservation in this state holds a place in the course. */
    boolean occupiesPlace();
}

