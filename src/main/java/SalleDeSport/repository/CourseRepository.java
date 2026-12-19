package SalleDeSport.repository;


public interface CourseRepository {

    Course save(Course course);

    void update(Course course);

    boolean deleteById(int id);

    Optional<Course> findById(int id);

    List<Course> findAll();

    /** Case-insensitive search on name, coach or description. */
    List<Course> search(String keyword);

    /** Courses from the given date that still have places. */
    List<Course> findAvailableFrom(LocalDate date);

    List<Course> findByCoachAndDate(String coach, LocalDate date);
}

