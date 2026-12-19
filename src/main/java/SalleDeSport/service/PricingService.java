package SalleDeSport.service;

public class PricingService {

    private final Map<MembershipType, PricingStrategy> strategies = new EnumMap<>(MembershipType.class);
    private final PeakHoursPolicy peakHoursPolicy;
    private final PricingConfig config;

    public PricingService(Collection<? extends PricingStrategy> strategies, PeakHoursPolicy peakHoursPolicy,
                          PricingConfig config) {
        for (PricingStrategy strategy : strategies) {
            this.strategies.put(strategy.getMembershipType(), strategy);
        }
        for (MembershipType type : MembershipType.values()) {
            if (!this.strategies.containsKey(type)) {
                throw new IllegalArgumentException("No pricing strategy for membership type " + type);
            }
        }
        this.peakHoursPolicy = peakHoursPolicy;
        this.config = config;
    }

    public PricingStrategy strategyFor(MembershipType type) {
        return strategies.get(type);
    }

    public PriceQuote quote(MembershipType type, TimePeriod period) {
        return strategyFor(type).calculate(period);
    }

    /** Price of one session of the given course for a member of the given type. */
    public PriceQuote quoteForCourse(MembershipType type, Course course) {
        return quote(type, periodOf(course.getStartTime()));
    }

    public TimePeriod periodOf(LocalTime startTime) {
        return peakHoursPolicy.periodOf(startTime);
    }

    /** The six combinations membership type x time period. */
    public List<PriceQuote> priceTable() {
        List<PriceQuote> table = new ArrayList<>();
        for (MembershipType type : MembershipType.values()) {
            for (TimePeriod period : TimePeriod.values()) {
                table.add(quote(type, period));
            }
        }
        return table;
    }

    public PricingConfig getConfig() {
        return config;
    }
}

