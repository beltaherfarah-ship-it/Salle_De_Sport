package com.gym.repository;

import com.gym.TestFixtures;
import com.gym.database.SqlExecutor;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.exception.DataAccessException;
import com.gym.model.Member;
import com.gym.model.MembershipSubscription;
import com.gym.model.StudentMembership;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberRepositoryIntegrationTest {

    @TempDir
    Path folder;

    private SqlExecutor sql;
    private MemberRepository repository;

    @BeforeEach
    void setUp() {
        sql = TestDatabase.executor(folder);
        repository = new SqliteMemberRepository(sql);
    }

    private Member newMember(String email) {
        return new Member("Alice", "Martin", email, "+33612345678", MembershipType.STUDENT, TestFixtures.TODAY,
                MemberStatus.ACTIVE);
    }

    @Test
    void savedMemberCanBeReadBack() {
        Member saved = repository.save(newMember("alice@mail.com"));

        assertTrue(saved.getId() > 0);
        Member loaded = repository.findById(saved.getId()).orElseThrow();
        assertEquals("Alice Martin", loaded.getFullName());
        assertEquals(MembershipType.STUDENT, loaded.getMembershipType());
        assertEquals(TestFixtures.TODAY, loaded.getRegistrationDate());
        assertEquals(MemberStatus.ACTIVE, loaded.getStatus());
    }

    @Test
    void memberIsUpdated() {
        Member member = repository.save(newMember("alice@mail.com"));
        member.setLastName("Durand");
        member.setStatus(MemberStatus.SUSPENDED);
        repository.update(member);

        Member loaded = repository.findById(member.getId()).orElseThrow();
        assertEquals("Durand", loaded.getLastName());
        assertEquals(MemberStatus.SUSPENDED, loaded.getStatus());
    }

    @Test
    void searchesByNameAndEmailAreCaseInsensitive() {
        repository.save(newMember("alice@mail.com"));
        Member bob = newMember("bob@mail.com");
        bob.setFirstName("Bob");
        bob.setLastName("Smith");
        repository.save(bob);

        assertEquals(1, repository.findByName("SMI").size());
        assertEquals(1, repository.findByName("bob smith").size());
        assertEquals(2, repository.findAll().size());
        assertTrue(repository.findByEmail("ALICE@mail.com").isPresent());
        assertFalse(repository.findByEmail("nobody@mail.com").isPresent());
    }

    @Test
    void uniqueEmailIsEnforcedByTheDatabase() {
        repository.save(newMember("alice@mail.com"));
        assertThrows(DataAccessException.class, () -> repository.save(newMember("alice@mail.com")));
    }

    @Test
    void deletingAMemberDeletesItsMemberships() {
        Member member = repository.save(newMember("alice@mail.com"));
        new SqliteMembershipRepository(sql).subscribe(
                MembershipSubscription.of(new StudentMembership(25), member.getId(), TestFixtures.TODAY));

        assertTrue(repository.deleteById(member.getId()));
        assertFalse(repository.findById(member.getId()).isPresent());
        assertEquals(0, sql.queryOne("SELECT COUNT(*) FROM memberships", rs -> rs.getInt(1)).orElseThrow());
        assertFalse(repository.deleteById(member.getId()));
    }
}
