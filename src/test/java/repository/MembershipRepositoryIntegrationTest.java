package com.gym.repository;

import com.gym.TestFixtures;
import com.gym.database.SqlExecutor;
import com.gym.decorator.PersonalCoachingDecorator;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.exception.DataAccessException;
import com.gym.model.Member;
import com.gym.model.MembershipSubscription;
import com.gym.model.PremiumMembership;
import com.gym.model.StudentMembership;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MembershipRepositoryIntegrationTest {

    @TempDir
    Path folder;

    private MembershipRepository repository;
    private MemberRepository members;
    private Member member;

    @BeforeEach
    void setUp() {
        SqlExecutor sql = TestDatabase.executor(folder);
        repository = new SqliteMembershipRepository(sql);
        members = new SqliteMemberRepository(sql);
        member = members.save(new Member("Alice", "Martin", "alice@mail.com", "0612345678", MembershipType.STUDENT,
                TestFixtures.TODAY, MemberStatus.ACTIVE));
    }

    @Test
    void subscriptionIsStoredWithItsBenefits() {
        MembershipSubscription saved = repository.subscribe(
                MembershipSubscription.of(new StudentMembership(25), member.getId(), TestFixtures.TODAY));

        MembershipSubscription loaded = repository.findActiveByMemberId(member.getId()).orElseThrow();
        assertEquals(saved.getId(), loaded.getId());
        assertEquals(MembershipType.STUDENT, loaded.getType());
        assertEquals(new StudentMembership(25).getBenefits(), loaded.getBenefits());
        assertEquals(TestFixtures.TODAY.plusMonths(6), loaded.getEndDate());
        assertTrue(loaded.isActive());
    }

    @Test
    void newSubscriptionReplacesTheActiveOneAndUpdatesMemberType() {
        repository.subscribe(MembershipSubscription.of(new StudentMembership(25), member.getId(), TestFixtures.TODAY));
        repository.subscribe(MembershipSubscription.of(
                new PersonalCoachingDecorator(new PremiumMembership(60), 15), member.getId(), TestFixtures.TODAY));

        List<MembershipSubscription> history = repository.findByMemberId(member.getId());
        assertEquals(2, history.size());
        assertEquals(1, history.stream().filter(MembershipSubscription::isActive).count());
        MembershipSubscription active = repository.findActiveByMemberId(member.getId()).orElseThrow();
        assertEquals(MembershipType.PREMIUM, active.getType());
        assertEquals(75.0, active.getMonthlyPrice());
        assertEquals(MembershipType.PREMIUM, members.findById(member.getId()).orElseThrow().getMembershipType());
    }

    @Test
    void subscriptionForUnknownMemberIsRejectedByForeignKey() {
        assertThrows(DataAccessException.class, () -> repository.subscribe(
                MembershipSubscription.of(new StudentMembership(25), 999, TestFixtures.TODAY)));
        assertFalse(repository.findActiveByMemberId(999).isPresent());
    }
}
