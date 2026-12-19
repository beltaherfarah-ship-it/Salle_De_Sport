package SalleDeSport.enums;

public enum MembershipType {
    STUDENT("Student"),
    STANDARD("Standard"),
    PREMIUM("Premium");

    private final String label;

    MembershipType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
