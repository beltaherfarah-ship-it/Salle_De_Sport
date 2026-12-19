package SalleDeSport.state;

public class CancelledState implements ReservationState {

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.CANCELLED;
    }

    @Override
    public ReservationState confirm() {
        throw new InvalidStateTransitionException("A cancelled reservation cannot be confirmed.");
    }

    @Override
    public ReservationState cancel() {
        throw new InvalidStateTransitionException("The reservation is already cancelled.");
    }

    @Override
    public boolean occupiesPlace() {
        return false;
    }
}

