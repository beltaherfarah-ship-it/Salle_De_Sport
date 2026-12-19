package SalleDeSport.model;

public record GymEvent(NotificationEvent type, Integer memberId, String memberName, String email,
                       String phone, String details, LocalDateTime occurredAt) {

    public GymEvent {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(occurredAt, "occurredAt");
    }

    /** Convenience constructor for an event concerning a member. */
    public static GymEvent forMember(NotificationEvent type, Member member, String details, LocalDateTime when) {
        return new GymEvent(type, member.getId(), member.getFullName(), member.getEmail(),
                member.getPhone(), details, when);
    }
}
