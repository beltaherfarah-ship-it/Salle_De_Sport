package SalleDeSport.util;

public record PricingConfig(
        Map<MembershipType, Double> monthlyFees,
        double personalCoachingFee,
        double spaAccessFee,
        double nutritionPlanFee,
        double baseSessionPrice,
        double studentDiscountRate,
        double premiumSurchargeRate,
        double offPeakDiscountRate,
        List<TimeRange> peakHours) {

    public static final String DEFAULT_RESOURCE = "/pricing.properties";

    public PricingConfig {
        Objects.requireNonNull(monthlyFees, "monthlyFees");
        for (MembershipType type : MembershipType.values()) {
            if (!monthlyFees.containsKey(type) || monthlyFees.get(type) < 0) {
                throw new IllegalArgumentException("Missing or negative monthly fee for " + type);
            }
        }
        monthlyFees = Map.copyOf(new EnumMap<>(monthlyFees));
        requirePositiveOrZero(personalCoachingFee, "personalCoachingFee");
        requirePositiveOrZero(spaAccessFee, "spaAccessFee");
        requirePositiveOrZero(nutritionPlanFee, "nutritionPlanFee");
        requirePositiveOrZero(baseSessionPrice, "baseSessionPrice");
        requireRate(studentDiscountRate, "studentDiscountRate");
        requireRate(premiumSurchargeRate, "premiumSurchargeRate");
        requireRate(offPeakDiscountRate, "offPeakDiscountRate");
        peakHours = List.copyOf(peakHours);
    }

    /** Monthly fee of the basic (undecorated) membership of the given type. */
    public double monthlyFee(MembershipType type) {
        return monthlyFees.get(type);
    }

    /** Default configuration, identical to the shipped pricing.properties file. */
    public static PricingConfig defaults() {
        Map<MembershipType, Double> fees = new EnumMap<>(MembershipType.class);
        fees.put(MembershipType.STUDENT, 25.0);
        fees.put(MembershipType.STANDARD, 40.0);
        fees.put(MembershipType.PREMIUM, 60.0);
        return new PricingConfig(fees, 15.0, 10.0, 8.0, 10.0, 0.30, 0.20, 0.20,
                List.of(TimeRange.parse("07:00-09:00"), TimeRange.parse("17:00-21:00")));
    }

    /** Loads the configuration from a classpath resource, falling back to defaults if absent. */
    public static PricingConfig load(String resource) {
        try (InputStream in = PricingConfig.class.getResourceAsStream(resource)) {
            if (in == null) {
                return defaults();
            }
            Properties properties = new Properties();
            properties.load(in);
            return fromProperties(properties);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read pricing configuration " + resource, e);
        }
    }

    public static PricingConfig fromProperties(Properties p) {
        Map<MembershipType, Double> fees = new EnumMap<>(MembershipType.class);
        fees.put(MembershipType.STUDENT, number(p, "membership.fee.student"));
        fees.put(MembershipType.STANDARD, number(p, "membership.fee.standard"));
        fees.put(MembershipType.PREMIUM, number(p, "membership.fee.premium"));
        List<TimeRange> peak = Arrays.stream(required(p, "peak.hours").split(","))
                .map(TimeRange::parse)
                .toList();
        return new PricingConfig(fees,
                number(p, "option.fee.personalCoaching"),
                number(p, "option.fee.spaAccess"),
                number(p, "option.fee.nutritionPlan"),
                number(p, "session.basePrice"),
                number(p, "discount.student"),
                number(p, "surcharge.premium"),
                number(p, "discount.offPeak"),
                peak);
    }

    private static String required(Properties p, String key) {
        String value = p.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing pricing property: " + key);
        }
        return value.trim();
    }

    private static double number(Properties p, String key) {
        try {
            return Double.parseDouble(required(p, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Pricing property is not a number: " + key, e);
        }
    }

    private static void requirePositiveOrZero(double value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " must be >= 0");
        }
    }

    private static void requireRate(double value, String name) {
        if (value < 0 || value >= 1) {
            throw new IllegalArgumentException(name + " must be between 0 and 1 (exclusive)");
        }
    }
}
