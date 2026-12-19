package SalleDeSport.state;


public class ConfirmedState implements ReservationState {

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.CONFIRMED;
    }

    @Override
    public ReservationState confirm() {
        throw new InvalidStateTransitionException("The reservation is already confirmed.");
    }

    @Override
    public ReservationState cancel() {
        return new CancelledState();
    }

    @Override
    public boolean occupiesPlace() {
        return true;
    }
}

