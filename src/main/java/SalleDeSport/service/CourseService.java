package SalleDeSport.service;

public class CourseService {

    private final CourseRepository courseRepository;
    private final ReservationRepository reservationRepository;
    private final MemberRepository memberRepository;
    private final Validator<Course> validator;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    public CourseService(CourseRepository courseRepository, ReservationRepository reservationRepository,
                         MemberRepository memberRepository, Validator<Course> validator,
                         EventPublisher eventPublisher, Clock clock) {
        this.courseRepository = courseRepository;
        this.reservationRepository = reservationRepository;
        this.memberRepository = memberRepository;
        this.validator = validator;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    public Course create(String name, String description, String coach, LocalDate date,
                         LocalTime startTime, LocalTime endTime, int maxCapacity) {
        Course course = new Course(trim(name), description == null ? "" : description.trim(), trim(coach),
                date, startTime, endTime, maxCapacity);
        validator.validateOrThrow(course);
        ensureNotInPast(date);
        ensureCoachAvailable(course);
        return courseRepository.save(course);
    }

    /** Updates name, description and maximum capacity (booked places are kept). */
    public Course updateDetails(int courseId, String name, String description, int maxCapacity) {
        Course course = findById(courseId);
        course.setName(trim(name));
        course.setDescription(description == null ? "" : description.trim());
        course.changeCapacity(maxCapacity);
        validator.validateOrThrow(course);
        courseRepository.update(course);
        return course;
    }

    /** Changes date and times, then notifies the members who booked the course. */
    public Course reschedule(int courseId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        Course course = findById(courseId);
        course.reschedule(date, startTime, endTime);
        validator.validateOrThrow(course);
        ensureNotInPast(date);
        ensureCoachAvailable(course);
        courseRepository.update(course);
        notifyScheduleChange(course);
        return course;
    }

    public Course assignCoach(int courseId, String coach) {
        Course course = findById(courseId);
        course.setCoach(trim(coach));
        validator.validateOrThrow(course);
        ensureCoachAvailable(course);
        courseRepository.update(course);
        return course;
    }

    /** Deletes a course that has no pending or confirmed reservation. */
    public void delete(int courseId) {
        Course course = findById(courseId);
        int active = reservationRepository.countActiveByCourseId(courseId);
        if (active > 0) {
            throw new BusinessRuleException("The course '" + course.getName() + "' has " + active
                    + " active reservation(s). Cancel them before deleting the course.");
        }
        courseRepository.deleteById(courseId);
    }

    public Course findById(int courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course", courseId));
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public List<Course> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new ValidationException("Please enter a keyword (course name, coach or description).");
        }
        return courseRepository.search(keyword);
    }

    /** Upcoming courses that still have available places. */
    public List<Course> findAvailable() {
        return courseRepository.findAvailableFrom(LocalDate.now(clock));
    }

    private void ensureNotInPast(LocalDate date) {
        if (date.isBefore(LocalDate.now(clock))) {
            throw new ValidationException("The course date cannot be in the past.");
        }
    }

    /** A coach cannot teach two courses at the same time. */
    private void ensureCoachAvailable(Course course) {
        for (Course other : courseRepository.findByCoachAndDate(course.getCoach(), course.getDate())) {
            if (other.getId() != course.getId() && other.overlaps(course)) {
                throw new BusinessRuleException("Schedule conflict: " + course.getCoach() + " already teaches '"
                        + other.getName() + "' from " + DateTimeUtils.format(other.getStartTime()) + " to "
                        + DateTimeUtils.format(other.getEndTime()) + " on " + other.getDate() + ".");
            }
        }
    }

    private void notifyScheduleChange(Course course) {
        String details = "Course: " + course.getName() + " - new schedule: " + course.getDate() + " "
                + DateTimeUtils.format(course.getStartTime()) + "-" + DateTimeUtils.format(course.getEndTime()) + ".";
        LocalDateTime now = LocalDateTime.now(clock).withNano(0);
        for (Reservation reservation : reservationRepository.findByCourseId(course.getId())) {
            if (reservation.getStatus().isActive()) {
                memberRepository.findById(reservation.getMemberId()).ifPresent(member -> eventPublisher.publish(
                        GymEvent.forMember(NotificationEvent.COURSE_SCHEDULE_CHANGED, member, details, now)));
            }
        }
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}

