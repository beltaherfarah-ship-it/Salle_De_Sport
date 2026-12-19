package SalleDeSport.service;

public class CourseValidator implements Validator<Course> {

    public static final int MAX_CAPACITY = 100;
    public static final Duration MAX_DURATION = Duration.ofHours(4);

    @Override
    public List<String> validate(Course course) {
        List<String> errors = new ArrayList<>();
        if (isBlank(course.getName())) {
            errors.add("Course name is required.");
        } else if (course.getName().length() > 60) {
            errors.add("Course name must not exceed 60 characters.");
        }
        if (course.getDescription() != null && course.getDescription().length() > 255) {
            errors.add("Description must not exceed 255 characters.");
        }
        if (isBlank(course.getCoach())) {
            errors.add("Coach is required.");
        }
        if (course.getDate() == null) {
            errors.add("Course date is required.");
        }
        if (course.getStartTime() == null || course.getEndTime() == null) {
            errors.add("Start and end times are required.");
        } else if (!course.getEndTime().isAfter(course.getStartTime())) {
            errors.add("End time must be after start time.");
        } else if (Duration.between(course.getStartTime(), course.getEndTime()).compareTo(MAX_DURATION) > 0) {
            errors.add("A course cannot last more than 4 hours.");
        }
        if (course.getMaxCapacity() < 1 || course.getMaxCapacity() > MAX_CAPACITY) {
            errors.add("Maximum capacity must be between 1 and " + MAX_CAPACITY + ".");
        }
        if (course.getAvailablePlaces() < 0 || course.getAvailablePlaces() > course.getMaxCapacity()) {
            errors.add("Available places must be between 0 and the maximum capacity.");
        }
        return errors;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

