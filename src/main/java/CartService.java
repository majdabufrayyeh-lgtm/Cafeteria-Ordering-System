import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The shopping cart: add (R4), update (R5) and remove (R6). */
final class CartService {
    private static final int MAX_QUANTITY = 20;
    private static final int MAX_LINES = 50;

    private final Map<Integer, Integer> lines = new LinkedHashMap<>();
    private final MenuService menu;

    CartService(MenuService menu) { this.menu = menu; }

    String add(int itemId, int quantity) {
        CafeteriaService.MenuItem item = menu.find(itemId);
        if (item == null || !item.isAvailable()) return "Item is unavailable";
        if (!isValidQuantity(quantity)) return "Quantity must be 1–20";
        if (!lines.containsKey(itemId) && lines.size() >= MAX_LINES) {
            return "Cart can contain at most 50 distinct items";
        }
        int total = lines.getOrDefault(itemId, 0) + quantity;
        if (!isValidQuantity(total)) return "Quantity must be 1–20";
        if (total > item.stock) return "Insufficient stock";
        lines.put(itemId, total);
        return "Item added to cart";
    }

    String update(int itemId, int quantity) {
        if (!lines.containsKey(itemId)) return "Cart item not found";
        if (!isValidQuantity(quantity)) return "Quantity must be 1–20";
        CafeteriaService.MenuItem item = menu.find(itemId);
        if (item == null || !item.isAvailable()) return "Item is unavailable";
        if (quantity > item.stock) return "Insufficient stock";
        lines.put(itemId, quantity);
        return "Cart quantity updated";
    }

    String remove(int itemId) {
        if (lines.isEmpty()) return "Cart is empty";
        return lines.remove(itemId) == null ? "Cart item not found" : "Item removed from cart";
    }

    double subtotal() {
        double total = 0;
        for (Map.Entry<Integer, Integer> line : lines.entrySet()) {
            CafeteriaService.MenuItem item = menu.find(line.getKey());
            if (item != null) total += item.price * line.getValue();
        }
        return Money.round(total);
    }

    Map<Integer, Integer> lines() { return Collections.unmodifiableMap(lines); }
    boolean isEmpty() { return lines.isEmpty(); }
    void clear() { lines.clear(); }

    private static boolean isValidQuantity(int quantity) { return quantity >= 1 && quantity <= MAX_QUANTITY; }
}
