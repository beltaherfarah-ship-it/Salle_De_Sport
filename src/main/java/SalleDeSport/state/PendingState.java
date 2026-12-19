package SalleDeSport.state;


public class PendingState implements ReservationState {

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.PENDING;
    }

    @Override
    public ReservationState confirm() {
        return new ConfirmedState();
    }

    @Override
    public ReservationState cancel() {
        return new CancelledState();
    }

    @Override
    public boolean occupiesPlace() {
        return false;
    }
}

