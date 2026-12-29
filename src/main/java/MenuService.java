import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Browsing (R3), searching (R16) and managing (R13, R14, R17) the menu. */
final class MenuService {
    private static final int MAX_PAGE = 50;
    private static final int MIN_KEYWORD = 2;
    private static final int MAX_KEYWORD = 30;
    private static final int MAX_STOCK = 500;
    private static final int NEW_ITEM_STOCK = 10;
    private static final double MIN_PRICE = 0.25;
    private static final double MAX_PRICE = 50.00;
    private static final int MIN_REASON = 5;
    private static final int MAX_REASON = 100;

    private final Map<Integer, CafeteriaService.MenuItem> items = new LinkedHashMap<>();
    private final AccountService accounts;
    private int nextId = 1;

    MenuService(AccountService accounts) { this.accounts = accounts; }

    List<CafeteriaService.MenuItem> list(int pageSize) {
        if (pageSize < 1 || pageSize > MAX_PAGE) {
            throw new IllegalArgumentException("Page size must be 1–50");
        }
        return items.values().stream().filter(item -> item.active).limit(pageSize).collect(Collectors.toList());
    }

    String describe(List<CafeteriaService.MenuItem> list) {
        if (list.isEmpty()) return "No items available";
        return list.stream()
                .map(item -> String.format(Locale.US, "%s %.2f JOD (%s)",
                        item.name, item.price, item.isAvailable() ? "Available" : "Sold out"))
                .collect(Collectors.joining("; "));
    }

    List<CafeteriaService.MenuItem> search(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        if (query.length() < MIN_KEYWORD || query.length() > MAX_KEYWORD) {
            throw new IllegalArgumentException("Keyword must be 2–30 characters");
        }
        return items.values().stream()
                .filter(item -> item.active && item.name.toLowerCase(Locale.ROOT).contains(query))
                .collect(Collectors.toList());
    }

    String addItem(String name, double price) {
        if (!accounts.isAdmin()) return "Access is denied";
        if (name == null || name.isBlank()) return "Name is required";
        if (!Double.isFinite(price) || price < MIN_PRICE || price > MAX_PRICE) return "Invalid price";
        if (items.values().stream().anyMatch(item -> item.name.equalsIgnoreCase(name.trim()))) {
            return "Item already exists";
        }
        add(name.trim(), Money.round(price), NEW_ITEM_STOCK);
        return "Item added";
    }

    String updateStock(int id, int quantity) {
        if (!accounts.isAdmin()) return "Access is denied";
        CafeteriaService.MenuItem item = items.get(id);
        if (item == null) return "Item not found";
        if (quantity < 0 || quantity > MAX_STOCK) return "Invalid stock quantity";
        item.stock = quantity;
        return quantity == 0 ? "Stock updated; item is sold out" : "Stock updated";
    }

    String deactivate(int id, String reason) {
        if (!accounts.isAdmin()) return "Access is denied";
        CafeteriaService.MenuItem item = items.get(id);
        if (item == null) return "Item not found";
        if (!item.active) return "Item is already inactive";
        int length = reason == null ? 0 : reason.trim().length();
        if (length < MIN_REASON || length > MAX_REASON) return "Invalid reason";
        item.active = false;
        return "Item deactivated";
    }

    void add(String name, double price, int stock) {
        items.put(nextId, new CafeteriaService.MenuItem(nextId, name, price, stock));
        nextId++;
    }

    void restore(int id, String name, double price, int stock, boolean active) {
        CafeteriaService.MenuItem item = new CafeteriaService.MenuItem(id, name, price, stock);
        item.active = active;
        items.put(id, item);
        nextId = Math.max(nextId, id + 1);
    }

    CafeteriaService.MenuItem find(int id) { return items.get(id); }
    Collection<CafeteriaService.MenuItem> all() { return Collections.unmodifiableCollection(items.values()); }

    void clear() {
        items.clear();
        nextId = 1;
    }
}
