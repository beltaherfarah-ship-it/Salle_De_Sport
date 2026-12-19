package com.gym.model;

import com.gym.TestFixtures;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberTest {

    @Test
    void fullNameCombinesFirstAndLastName() {
        Member member = TestFixtures.member(1, MembershipType.STUDENT);
        assertEquals("Alice Martin", member.getFullName());
    }

    @Test
    void onlyActiveMembersAreActive() {
        Member member = TestFixtures.member(1, MembershipType.STANDARD);
        assertTrue(member.isActive());
        member.setStatus(MemberStatus.SUSPENDED);
        assertFalse(member.isActive());
    }

    @Test
    void copyIsIndependentFromOriginal() {
        Member original = TestFixtures.member(3, MembershipType.PREMIUM);
        Member copy = original.copy();
        copy.setLastName("Durand");

        assertNotSame(original, copy);
        assertEquals("Martin", original.getLastName());
        assertEquals(3, copy.getId());
        assertTrue(copy.toString().contains("Durand"));
    }
}
