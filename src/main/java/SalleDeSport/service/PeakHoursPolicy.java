package SalleDeSport.service;

public class PeakHoursPolicy {

    private final PricingConfig config;

    public PeakHoursPolicy(PricingConfig config) {
        this.config = config;
    }

    public TimePeriod periodOf(LocalTime startTime) {
        boolean peak = config.peakHours().stream().anyMatch(range -> range.contains(startTime));
        return peak ? TimePeriod.PEAK : TimePeriod.OFF_PEAK;
    }
}
