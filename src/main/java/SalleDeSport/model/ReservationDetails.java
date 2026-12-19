package SalleDeSport.model;


public record ReservationDetails(int reservationId, int memberId, String memberName, int courseId,
                                 String courseName, LocalDate courseDate, LocalTime startTime,
                                 ReservationStatus status, double price, TimePeriod period,
                                 LocalDateTime createdAt) {
}
