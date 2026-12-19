package SalleDeSport.state;

public final class ReservationStates {

    private ReservationStates() {
    }

    public static ReservationState of(ReservationStatus status) {
        Objects.requireNonNull(status, "status");
        return switch (status) {
            case PENDING -> new PendingState();
            case CONFIRMED -> new ConfirmedState();
            case CANCELLED -> new CancelledState();
        };
    }
}

