package SalleDeSport.model;

public class Course {

    private int id;
    private String name;
    private String description;
    private String coach;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
    private int availablePlaces;

    /** Constructor for a new course: every place is available. */
    public Course(String name, String description, String coach, LocalDate date,
                  LocalTime startTime, LocalTime endTime, int maxCapacity) {
        this(0, name, description, coach, date, startTime, endTime, maxCapacity, maxCapacity);
    }

    /** Constructor used when a course is loaded from the database. */
    public Course(int id, String name, String description, String coach, LocalDate date,
                  LocalTime startTime, LocalTime endTime, int maxCapacity, int availablePlaces) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.coach = coach;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
        this.availablePlaces = availablePlaces;
    }

    public Course copy() {
        return new Course(id, name, description, coach, date, startTime, endTime, maxCapacity, availablePlaces);
    }

    public boolean hasAvailablePlaces() {
        return availablePlaces > 0;
    }

    public int getBookedPlaces() {
        return maxCapacity - availablePlaces;
    }

    /** True when both courses happen on the same day and their time slots overlap. */
    public boolean overlaps(Course other) {
        return date.equals(other.date)
                && startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    /**
     * Changes the maximum capacity while keeping the places already booked.
     *
     * @throws BusinessRuleException if the new capacity is lower than the booked places
     */
    public void changeCapacity(int newMaxCapacity) {
        int booked = getBookedPlaces();
        if (newMaxCapacity < booked) {
            throw new BusinessRuleException("Capacity cannot be lower than the " + booked
                    + " places already booked.");
        }
        this.maxCapacity = newMaxCapacity;
        this.availablePlaces = newMaxCapacity - booked;
    }

    public void reschedule(LocalDate newDate, LocalTime newStart, LocalTime newEnd) {
        this.date = newDate;
        this.startTime = newStart;
        this.endTime = newEnd;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoach() {
        return coach;
    }

    public void setCoach(String coach) {
        this.coach = coach;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getAvailablePlaces() {
        return availablePlaces;
    }

    @Override
    public String toString() {
        return "Course{id=" + id + ", name='" + name + "', coach='" + coach + "', date=" + date
                + ", " + startTime + "-" + endTime + ", places=" + availablePlaces + "/" + maxCapacity + "}";
    }
}

