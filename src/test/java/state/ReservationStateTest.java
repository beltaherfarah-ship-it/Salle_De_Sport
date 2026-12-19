package com.gym.state;

import com.gym.TestFixtures;
import com.gym.enums.ReservationStatus;
import com.gym.enums.TimePeriod;
import com.gym.exception.InvalidStateTransitionException;
import com.gym.model.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * State pattern tests: valid and invalid transitions.
 */
class ReservationStateTest {

    @Test
    void newReservationIsPending() {
        Reservation reservation = new Reservation(1, 2, 10.0, TimePeriod.PEAK, TestFixtures.NOW);
        assertEquals(ReservationStatus.PENDING, reservation.getStatus());
        assertInstanceOf(PendingState.class, reservation.getState());
        assertFalse(reservation.occupiesPlace());
    }

    @Test
    void pendingCanBeConfirmed() {
        Reservation reservation = new Reservation(1, 2, 10.0, TimePeriod.PEAK, TestFixtures.NOW);
        LocalDateTime later = TestFixtures.NOW.plusHours(1);
        reservation.confirm(later);

        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        assertTrue(reservation.occupiesPlace());
        assertEquals(later, reservation.getUpdatedAt());
    }

    @Test
    void pendingCanBeCancelled() {
        assertInstanceOf(CancelledState.class, new PendingState().cancel());
    }

    @Test
    void confirmedCanBeCancelled() {
        Reservation reservation = TestFixtures.reservation(1, 1, 1, ReservationStatus.CONFIRMED);
        reservation.cancel(TestFixtures.NOW);
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertFalse(reservation.occupiesPlace());
    }

    @Test
    void confirmedCannotBeConfirmedAgain() {
        Reservation reservation = TestFixtures.reservation(1, 1, 1, ReservationStatus.CONFIRMED);
        assertThrows(InvalidStateTransitionException.class, () -> reservation.confirm(TestFixtures.NOW));
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    void cancelledCannotBeConfirmed() {
        Reservation reservation = TestFixtures.reservation(1, 1, 1, ReservationStatus.CANCELLED);
        assertThrows(InvalidStateTransitionException.class, () -> reservation.confirm(TestFixtures.NOW));
    }

    @Test
    void cancelledCannotBeCancelledAgain() {
        Reservation reservation = TestFixtures.reservation(1, 1, 1, ReservationStatus.CANCELLED);
        assertThrows(InvalidStateTransitionException.class, () -> reservation.cancel(TestFixtures.NOW));
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    void persistedStatusIsConvertedToStateObject() {
        assertInstanceOf(PendingState.class, ReservationStates.of(ReservationStatus.PENDING));
        assertInstanceOf(ConfirmedState.class, ReservationStates.of(ReservationStatus.CONFIRMED));
        assertInstanceOf(CancelledState.class, ReservationStates.of(ReservationStatus.CANCELLED));
        assertThrows(NullPointerException.class, () -> ReservationStates.of(null));
    }

    @Test
    void onlyConfirmedStateOccupiesAPlace() {
        assertFalse(new PendingState().occupiesPlace());
        assertTrue(new ConfirmedState().occupiesPlace());
        assertFalse(new CancelledState().occupiesPlace());
    }
}
