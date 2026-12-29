/** Rounding for amounts in JOD. */
final class Money {
    private Money() { }

    static double round(double amount) { return Math.round(amount * 100.0) / 100.0; }
}
