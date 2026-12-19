package com.gym.service;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.exception.ValidationException;
import com.gym.model.Course;
import com.gym.model.Member;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {

    private final MemberValidator memberValidator = new MemberValidator();
    private final CourseValidator courseValidator = new CourseValidator();

    @Test
    void validMemberHasNoError() {
        assertTrue(memberValidator.validate(TestFixtures.member(1, MembershipType.STUDENT)).isEmpty());
    }

    @Test
    void namesWithAccentsHyphensAndApostrophesAreAccepted() {
        Member member = TestFixtures.member(1, MembershipType.STUDENT);
        member.setFirstName("Jean-Hélène");
        member.setLastName("D'Arc");
        assertDoesNotThrow(() -> memberValidator.validateOrThrow(member));
    }

    @Test
    void invalidMemberFieldsAreReported() {
        Member member = new Member("J4ck", "", "a@b", "12ab", null, null, null);
        List<String> errors = memberValidator.validate(member);
        assertEquals(7, errors.size(), errors.toString());
    }

    @Test
    void validCourseHasNoError() {
        assertTrue(courseValidator.validate(TestFixtures.course(1, LocalTime.of(10, 0), 10, 10)).isEmpty());
    }

    @Test
    void invalidCourseFieldsAreReported() {
        Course course = new Course(1, "", "x".repeat(300), " ", null, null, null, 0, 5);
        List<String> errors = courseValidator.validate(course);
        assertEquals(7, errors.size(), errors.toString());
    }

    @Test
    void courseLongerThanFourHoursIsRejected() {
        Course course = new Course("Marathon", "", "Coach", TestFixtures.TODAY, LocalTime.of(8, 0),
                LocalTime.of(13, 0), 10);
        assertThrows(ValidationException.class, () -> courseValidator.validateOrThrow(course));
    }

    @Test
    void tooLongCourseNameIsRejected() {
        Course course = new Course("n".repeat(61), "", "Coach", TestFixtures.TODAY, LocalTime.of(8, 0),
                LocalTime.of(9, 0), 10);
        assertEquals(1, courseValidator.validate(course).size());
    }
}
