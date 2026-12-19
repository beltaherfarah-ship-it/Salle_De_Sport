package com.gym.service;

import com.gym.TestFixtures;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.enums.NotificationEvent;
import com.gym.exception.BusinessRuleException;
import com.gym.exception.DuplicateEntityException;
import com.gym.exception.EntityNotFoundException;
import com.gym.exception.ValidationException;
import com.gym.interfaces.EventPublisher;
import com.gym.model.GymEvent;
import com.gym.model.Member;
import com.gym.repository.MemberRepository;
import com.gym.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests of MemberService: repositories and publisher are mocked with Mockito.
 */
class MemberServiceTest {

    private MemberRepository memberRepository;
    private ReservationRepository reservationRepository;
    private EventPublisher publisher;
    private MemberService service;

    @BeforeEach
    void setUp() {
        memberRepository = mock(MemberRepository.class);
        reservationRepository = mock(ReservationRepository.class);
        publisher = mock(EventPublisher.class);
        service = new MemberService(memberRepository, reservationRepository, new MemberValidator(), publisher,
                TestFixtures.CLOCK);

        when(memberRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> {
            Member member = invocation.getArgument(0);
            member.setId(42);
            return member;
        });
    }

    @Test
    void successfulRegistration() {
        Member member = service.register(" Alice ", "Martin", "ALICE.Martin@Mail.com ", "+33 6 12 34 56 78",
                MembershipType.STUDENT);

        assertEquals(42, member.getId());
        assertEquals("Alice", member.getFirstName());
        assertEquals("alice.martin@mail.com", member.getEmail());
        assertEquals("+33612345678", member.getPhone());
        assertEquals(MemberStatus.ACTIVE, member.getStatus());
        assertEquals(TestFixtures.TODAY, member.getRegistrationDate());

        ArgumentCaptor<GymEvent> event = ArgumentCaptor.forClass(GymEvent.class);
        verify(publisher).publish(event.capture());
        assertEquals(NotificationEvent.MEMBER_REGISTERED, event.getValue().type());
        assertEquals(42, event.getValue().memberId());
    }

    @Test
    void invalidEmailIsRejected() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.register("Bob", "Smith", "not-an-email", "0612345678", MembershipType.STANDARD));

        assertTrue(e.getMessage().contains("Email format is invalid"));
        verify(memberRepository, never()).save(any());
        verify(publisher, never()).publish(any());
    }

    @Test
    void emptyRequiredFieldsAreRejected() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.register("", "  ", "", "", MembershipType.STANDARD));

        assertEquals(4, e.getErrors().size());
        verify(memberRepository, never()).save(any());
    }

    @Test
    void duplicateEmailIsRejected() {
        when(memberRepository.findByEmail("alice@mail.com"))
                .thenReturn(Optional.of(TestFixtures.member(7, MembershipType.STANDARD)));

        assertThrows(DuplicateEntityException.class,
                () -> service.register("Alice", "Other", "Alice@mail.com", "0612345678", MembershipType.STANDARD));
        verify(memberRepository, never()).save(any());
        verify(publisher, never()).publish(any());
    }

    @Test
    void modification() {
        Member existing = TestFixtures.member(5, MembershipType.STANDARD);
        when(memberRepository.findById(5)).thenReturn(Optional.of(existing));
        when(memberRepository.findByEmail(existing.getEmail())).thenReturn(Optional.of(existing));

        Member changes = existing.copy();
        changes.setLastName("Durand");
        changes.setStatus(MemberStatus.SUSPENDED);
        service.update(changes);

        ArgumentCaptor<Member> saved = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).update(saved.capture());
        assertEquals("Durand", saved.getValue().getLastName());
        assertEquals(MemberStatus.SUSPENDED, saved.getValue().getStatus());
    }

    @Test
    void modificationWithEmailOfAnotherMemberIsRejected() {
        Member existing = TestFixtures.member(5, MembershipType.STANDARD);
        when(memberRepository.findById(5)).thenReturn(Optional.of(existing));
        when(memberRepository.findByEmail("taken@mail.com"))
                .thenReturn(Optional.of(TestFixtures.member(9, MembershipType.PREMIUM)));

        Member changes = existing.copy();
        changes.setEmail("taken@mail.com");
        assertThrows(DuplicateEntityException.class, () -> service.update(changes));
        verify(memberRepository, never()).update(any());
    }

    @Test
    void modificationOfUnknownMemberIsRejected() {
        when(memberRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> service.update(TestFixtures.member(99, MembershipType.STUDENT)));
    }

    @Test
    void deletion() {
        when(memberRepository.findById(5)).thenReturn(Optional.of(TestFixtures.member(5, MembershipType.STUDENT)));
        when(reservationRepository.countActiveByMemberId(5)).thenReturn(0);

        service.delete(5);

        verify(memberRepository).deleteById(5);
    }

    @Test
    void deletionWithActiveReservationsIsRejected() {
        when(memberRepository.findById(5)).thenReturn(Optional.of(TestFixtures.member(5, MembershipType.STUDENT)));
        when(reservationRepository.countActiveByMemberId(5)).thenReturn(2);

        assertThrows(BusinessRuleException.class, () -> service.delete(5));
        verify(memberRepository, never()).deleteById(anyInt());
    }

    @Test
    void searches() {
        Member alice = TestFixtures.member(1, MembershipType.STUDENT);
        when(memberRepository.findAll()).thenReturn(List.of(alice));
        when(memberRepository.findByName("ali")).thenReturn(List.of(alice));
        when(memberRepository.findByEmail("alice1@mail.com")).thenReturn(Optional.of(alice));

        assertEquals(1, service.findAll().size());
        assertEquals(1, service.searchByName("ali").size());
        assertTrue(service.findByEmail(" ALICE1@mail.com ").isPresent());
        assertThrows(ValidationException.class, () -> service.searchByName(" "));
        assertThrows(ValidationException.class, () -> service.findByEmail(""));
        assertThrows(EntityNotFoundException.class, () -> service.findById(123));
    }
}
