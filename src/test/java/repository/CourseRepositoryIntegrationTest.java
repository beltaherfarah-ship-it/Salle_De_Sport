package com.gym.repository;

import com.gym.TestFixtures;
import com.gym.model.Course;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseRepositoryIntegrationTest {

    @TempDir
    Path folder;

    private CourseRepository repository;

    @BeforeEach
    void setUp() {
        repository = new SqliteCourseRepository(TestDatabase.executor(folder));
    }

    private Course course(String name, String coach, int daysFromToday, LocalTime start, int max) {
        return new Course(name, name + " description", coach, TestFixtures.TODAY.plusDays(daysFromToday), start,
                start.plusHours(1), max);
    }

    @Test
    void savedCourseCanBeReadBack() {
        Course saved = repository.save(course("Pilates", "Sophie", 2, LocalTime.of(10, 30), 12));

        Course loaded = repository.findById(saved.getId()).orElseThrow();
        assertEquals("Pilates", loaded.getName());
        assertEquals(LocalTime.of(10, 30), loaded.getStartTime());
        assertEquals(LocalTime.of(11, 30), loaded.getEndTime());
        assertEquals(12, loaded.getAvailablePlaces());
    }

    @Test
    void courseIsUpdatedAndDeleted() {
        Course course = repository.save(course("Pilates", "Sophie", 2, LocalTime.of(10, 0), 12));
        course.setCoach("Marc");
        course.changeCapacity(20);
        repository.update(course);

        Course loaded = repository.findById(course.getId()).orElseThrow();
        assertEquals("Marc", loaded.getCoach());
        assertEquals(20, loaded.getMaxCapacity());

        assertTrue(repository.deleteById(course.getId()));
        assertFalse(repository.findById(course.getId()).isPresent());
    }

    @Test
    void searchAndFilters() {
        repository.save(course("Morning Yoga", "Sophie", 1, LocalTime.of(7, 0), 10));
        repository.save(course("Spinning", "Julien", 1, LocalTime.of(18, 0), 10));
        Course full = course("Boxing", "Karim", 3, LocalTime.of(14, 0), 2);
        repository.save(new Course(0, full.getName(), "", full.getCoach(), full.getDate(), full.getStartTime(),
                full.getEndTime(), 2, 0));
        repository.save(course("Old Yoga", "Sophie", -5, LocalTime.of(7, 0), 10));

        assertEquals(2, repository.search("YOGA").size());
        assertEquals(1, repository.search("julien").size());
        assertEquals(4, repository.findAll().size());
        assertEquals(2, repository.findAvailableFrom(TestFixtures.TODAY).size(), "full and past courses excluded");
        assertEquals(1, repository.findByCoachAndDate("sophie", TestFixtures.TODAY.plusDays(1)).size());
    }
}
