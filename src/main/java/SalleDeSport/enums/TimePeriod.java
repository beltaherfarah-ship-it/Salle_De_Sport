package SalleDeSport.enums;

public enum TimePeriod {
    PEAK("Peak hours"),
    OFF_PEAK("Off-peak hours");

    private final String label;

    TimePeriod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
