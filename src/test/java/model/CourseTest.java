package com.gym.model;

import com.gym.TestFixtures;
import com.gym.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseTest {

    @Test
    void newCourseHasAllPlacesAvailable() {
        Course course = new Course("Spinning", "", "Julien", TestFixtures.TODAY, LocalTime.of(18, 0),
                LocalTime.of(19, 0), 20);
        assertEquals(20, course.getAvailablePlaces());
        assertEquals(0, course.getBookedPlaces());
        assertTrue(course.hasAvailablePlaces());
    }

    @Test
    void fullCourseHasNoAvailablePlace() {
        Course course = TestFixtures.course(1, LocalTime.of(10, 0), 2, 0);
        assertFalse(course.hasAvailablePlaces());
        assertEquals(2, course.getBookedPlaces());
    }

    @Test
    void changingCapacityKeepsBookedPlaces() {
        Course course = TestFixtures.course(1, LocalTime.of(10, 0), 10, 6); // 4 booked
        course.changeCapacity(15);
        assertEquals(15, course.getMaxCapacity());
        assertEquals(11, course.getAvailablePlaces());
    }

    @Test
    void capacityCannotBeLowerThanBookedPlaces() {
        Course course = TestFixtures.course(1, LocalTime.of(10, 0), 10, 6); // 4 booked
        assertThrows(BusinessRuleException.class, () -> course.changeCapacity(3));
    }

    @Test
    void overlappingCoursesAreDetected() {
        Course a = TestFixtures.course(1, LocalTime.of(10, 0), 10, 10);        // 10:00-11:00
        Course b = TestFixtures.course(2, LocalTime.of(10, 30), 10, 10);       // 10:30-11:30
        Course c = TestFixtures.course(3, LocalTime.of(11, 0), 10, 10);        // 11:00-12:00
        assertTrue(a.overlaps(b));
        assertFalse(a.overlaps(c), "Back-to-back courses do not overlap");
    }

    @Test
    void rescheduleChangesDateAndTimes() {
        Course course = TestFixtures.course(1, LocalTime.of(10, 0), 10, 10);
        course.reschedule(TestFixtures.TODAY.plusDays(5), LocalTime.of(14, 0), LocalTime.of(15, 0));
        assertEquals(TestFixtures.TODAY.plusDays(5), course.getDate());
        assertEquals(LocalTime.of(14, 0), course.getStartTime());
        assertEquals(LocalTime.of(15, 0), course.getEndTime());
    }
}
