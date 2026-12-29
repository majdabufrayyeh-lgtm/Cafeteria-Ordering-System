import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Automatic discount (R9) and discount codes (R18). Discounts never stack. */
final class DiscountService {
    private static final double RATE = 0.10;
    private static final double AUTOMATIC_MINIMUM = 20.00;
    private static final double CODE_MINIMUM = 5.00;
    private static final double CODE_MAXIMUM = 100.00;

    private final Map<String, Double> codes = Map.of("SAVE10", RATE);
    private final Set<String> expiredCodes = Set.of("OLD10");
    private String appliedCode = "";

    String describeTotal(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal <= 0) return "Invalid subtotal amount";
        double discount = subtotal >= AUTOMATIC_MINIMUM ? subtotal * RATE : 0;
        return String.format(Locale.US, "Discount: %.2f, Total: %.2f JOD", discount, subtotal - discount);
    }

    String apply(String code, double subtotal) {
        if (code == null || code.isBlank()) return "Discount code is required";
        String key = code.trim().toUpperCase(Locale.ROOT);
        clear();
        if (expiredCodes.contains(key)) return "Code has expired";
        Double rate = codes.get(key);
        if (rate == null) return "Invalid discount code";
        if (!isEligibleForCode(subtotal)) return "Subtotal not eligible";
        appliedCode = key;
        return String.format(Locale.US, "Discount applied. Total: %.2f JOD", subtotal * (1 - rate));
    }

    /** The amount to charge; an applied code is checked again against the real subtotal. */
    double totalFor(double subtotal) {
        boolean automatic = subtotal >= AUTOMATIC_MINIMUM;
        boolean byCode = !appliedCode.isEmpty() && isEligibleForCode(subtotal);
        return automatic || byCode ? Money.round(subtotal * (1 - RATE)) : subtotal;
    }

    void clear() { appliedCode = ""; }

    private static boolean isEligibleForCode(double subtotal) {
        return subtotal >= CODE_MINIMUM && subtotal <= CODE_MAXIMUM;
    }
}
