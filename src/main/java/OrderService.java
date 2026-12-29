import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Order placement (R7), cancellation (R8), payment (R10), history (R11), status (R12) and rating (R15). */
final class OrderService {
    private static final int CANCEL_WINDOW_MINUTES = 5;
    private static final int MAX_HISTORY_PAGE = 20;
    private static final int MAX_PREPARATION_MINUTES = 60;

    private final Map<Integer, CafeteriaService.Order> orders = new LinkedHashMap<>();
    private final AccountService accounts;
    private final MenuService menu;
    private final CartService cart;
    private final DiscountService discounts;
    private int nextId = 1;

    OrderService(AccountService accounts, MenuService menu, CartService cart, DiscountService discounts) {
        this.accounts = accounts;
        this.menu = menu;
        this.cart = cart;
        this.discounts = discounts;
    }

    String place(String orderType) {
        if (!"PICKUP".equalsIgnoreCase(orderType) && !"DINE-IN".equalsIgnoreCase(orderType)) {
            return "Unsupported order type";
        }
        if (!accounts.isSignedIn()) return "Please log in";
        if (cart.isEmpty()) return "Cart is empty";
        for (Map.Entry<Integer, Integer> line : cart.lines().entrySet()) {
            CafeteriaService.MenuItem item = menu.find(line.getKey());
            if (item == null || !item.isAvailable() || item.stock < line.getValue()) {
                String name = item == null ? "#" + line.getKey() : item.name;
                return "Cart contains unavailable item: " + name;
            }
        }
        CafeteriaService.Order order = new CafeteriaService.Order(
                nextId++, accounts.signedInEmail(), cart.lines(), discounts.totalFor(cart.subtotal()));
        order.type = orderType.toUpperCase(Locale.ROOT);
        orders.put(order.id, order);
        order.items.forEach((itemId, quantity) -> menu.find(itemId).stock -= quantity);
        cart.clear();
        discounts.clear();
        return String.format(Locale.US, "Order placed successfully: #%d (%s), Total: %.2f JOD",
                order.id, order.type, order.total);
    }

    String cancel(int id) {
        if (id < 1) return "Invalid order ID";
        CafeteriaService.Order order = orders.get(id);
        if (order == null) return "Order not found";
        if (!isOwn(order)) return "Access denied";
        if ("PREPARING".equals(order.status)) return "Cannot cancel order after preparation started";
        if (!"PENDING".equals(order.status)) return "Order cannot be cancelled";
        if (Duration.between(order.createdAt, Instant.now()).toMinutes() > CANCEL_WINDOW_MINUTES) {
            return "Cancellation window expired";
        }
        order.items.forEach(this::returnToStock);
        order.status = "CANCELLED";
        if ("PAID".equals(order.paymentStatus)) order.paymentStatus = "REFUNDED";
        return "Order cancelled successfully";
    }

    String pay(int id, double amount) {
        if (id < 1) return "Invalid order ID";
        CafeteriaService.Order order = orders.get(id);
        if (order == null) return "Order not found";
        if ("PAID".equals(order.paymentStatus)) return "Order is already paid";
        if ("CANCELLED".equals(order.status)) return "Order is not payable";
        if (!Double.isFinite(amount) || amount <= 0) return "Invalid payment amount";
        if (amount < order.total) return "Insufficient payment amount";
        order.paymentStatus = "PAID";
        return String.format(Locale.US, "Payment successful, Change: %.2f", amount - order.total);
    }

    List<CafeteriaService.Order> history(int pageSize) {
        if (!accounts.isSignedIn()) throw new SecurityException("Please log in");
        if (pageSize < 1 || pageSize > MAX_HISTORY_PAGE) {
            throw new IllegalArgumentException("Page size must be 1–20");
        }
        return orders.values().stream()
                .filter(this::isOwn)
                .sorted(Comparator.comparingInt((CafeteriaService.Order order) -> order.id).reversed())
                .limit(pageSize)
                .collect(Collectors.toList());
    }

    String view(int id) {
        if (!accounts.isSignedIn()) return "Please log in";
        CafeteriaService.Order order = orders.get(id);
        if (order == null) return "Order not found";
        return isOwn(order) ? describe(order) : "Access denied";
    }

    String describe(CafeteriaService.Order order) {
        String line = String.format(Locale.US, "#%d | %s | %.2f JOD | %s | %s | %s",
                order.id, order.date, order.total, order.status, order.paymentStatus, order.type);
        if ("PREPARING".equals(order.status)) {
            return line + " | Ready in about " + order.preparationMinutes + " min";
        }
        return line;
    }

    String describe(List<CafeteriaService.Order> list) {
        if (list.isEmpty()) return "No orders yet";
        return list.stream().map(this::describe).collect(Collectors.joining("\n"));
    }

    String updateStatus(int id, String newStatus, int preparationMinutes) {
        if (!accounts.isStaff()) return "Access denied";
        CafeteriaService.Order order = orders.get(id);
        if (order == null) return "Order not found";
        String target = newStatus == null ? "" : newStatus.toUpperCase(Locale.ROOT);
        boolean preparing = "PREPARING".equals(target);
        if (preparing && (preparationMinutes < 1 || preparationMinutes > MAX_PREPARATION_MINUTES)) {
            return "Invalid preparation time";
        }
        if (!target.equals(nextStatus(order.status))) return "Invalid status transition";
        order.status = target;
        if (preparing) order.preparationMinutes = preparationMinutes;
        return "Order status updated";
    }

    String rate(int id, int rating) {
        CafeteriaService.Order order = orders.get(id);
        if (order == null) return "Order not found";
        if (!isOwn(order)) return "Access denied";
        if (!"COMPLETED".equals(order.status)) return "Only completed orders can be rated";
        if (order.rating != null) return "Order already rated";
        if (rating < 1 || rating > 5) return "Rating must be 1–5";
        order.rating = rating;
        return "Thank you for your rating";
    }

    void add(CafeteriaService.Order order) {
        orders.put(order.id, order);
        nextId = Math.max(nextId, order.id + 1);
    }

    CafeteriaService.Order find(int id) { return orders.get(id); }
    Collection<CafeteriaService.Order> all() { return Collections.unmodifiableCollection(orders.values()); }

    void clear() {
        orders.clear();
        nextId = 1;
    }

    private boolean isOwn(CafeteriaService.Order order) {
        return order.customerEmail.equals(accounts.signedInEmail());
    }

    private void returnToStock(int itemId, int quantity) {
        CafeteriaService.MenuItem item = menu.find(itemId);
        if (item != null) item.stock += quantity;
    }

    private static String nextStatus(String status) {
        switch (status) {
            case "PENDING": return "PREPARING";
            case "PREPARING": return "READY";
            case "READY": return "COMPLETED";
            default: return null;
        }
    }
}
