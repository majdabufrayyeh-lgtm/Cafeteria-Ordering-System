import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/** Sales report for an inclusive period of 1 to 31 days (R20). */
final class ReportService {
    private static final int MAX_DAYS = 31;

    private final AccountService accounts;
    private final OrderService orders;

    ReportService(AccountService accounts, OrderService orders) {
        this.accounts = accounts;
        this.orders = orders;
    }

    CafeteriaService.SalesReport sales(LocalDate from, LocalDate to) {
        if (!accounts.isAdmin()) throw new SecurityException("Access is denied");
        if (from == null || to == null || to.isBefore(from) || ChronoUnit.DAYS.between(from, to) >= MAX_DAYS) {
            throw new IllegalArgumentException("Invalid period");
        }
        List<CafeteriaService.Order> completed = orders.all().stream()
                .filter(order -> "COMPLETED".equals(order.status))
                .filter(order -> !order.date.isBefore(from) && !order.date.isAfter(to))
                .collect(Collectors.toList());
        double total = completed.stream().mapToDouble(order -> order.total).sum();
        return new CafeteriaService.SalesReport(completed.size(), total);
    }
}
