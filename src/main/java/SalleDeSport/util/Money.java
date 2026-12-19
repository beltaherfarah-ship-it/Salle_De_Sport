package SalleDeSport.util;


public final class Money {

    private Money() {
    }

    /** Rounds an amount to two decimals (half-up, like a cash register). */
    public static double round(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /** Formats an amount, e.g. {@code 12.5 -> "12.50 EUR"}. */
    public static String format(double amount) {
        return String.format(Locale.ROOT, "%.2f EUR", round(amount));
    }

    /** Formats a rate, e.g. {@code 0.2 -> "20%"}. */
    public static String percent(double rate) {
        return Math.round(rate * 100) + "%";
    }
}

