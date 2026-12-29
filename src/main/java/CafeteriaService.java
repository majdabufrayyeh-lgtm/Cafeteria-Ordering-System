import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Single entry point for the UI, database and tests.
 * Each business area lives in its own class; this class only connects them.
 */
public class CafeteriaService {
    public static final class User {
        public final String name, email, role;
        private String password;
        User(String name, String email, String password, String role) {
            this.name=name; this.email=email; this.password=password; this.role=role;
        }
        String passwordValue(){ return password; }
        void setPassword(String hashed){ password=hashed; }
    }
    public static final class MenuItem {
        public final int id; public final String name; public double price; public int stock; public boolean active=true;
        MenuItem(int id,String name,double price,int stock){this.id=id;this.name=name;this.price=price;this.stock=stock;}
        public boolean isAvailable(){return active && stock>0;}
    }
    public static final class Order {
        public final int id; public final String customerEmail; public final LocalDate date;
        public final Map<Integer,Integer> items; public final double total; public String status="PENDING";
        public Integer rating; public int preparationMinutes; public Instant createdAt;
        public String paymentStatus="UNPAID", type="PICKUP";
        Order(int id,String email,Map<Integer,Integer> items,double total){this(id,email,items,total,LocalDate.now(),Instant.now());}
        Order(int id,String email,Map<Integer,Integer> items,double total,LocalDate date){this(id,email,items,total,date,Instant.now());}
        Order(int id,String email,Map<Integer,Integer> items,double total,LocalDate date,Instant createdAt){this.id=id;customerEmail=email;this.items=new LinkedHashMap<>(items);this.total=total;this.date=date;this.createdAt=createdAt;}
    }
    public static final class SalesReport {
        public final int orderCount; public final double totalSales;
        SalesReport(int count,double total){orderCount=count;totalSales=Money.round(total);}
        @Override public String toString(){return String.format(Locale.US,"Orders: %d, Total sales: %.2f JOD",orderCount,totalSales);}
    }

    private final AccountService accounts = new AccountService();
    private final MenuService menu = new MenuService(accounts);
    private final CartService cart = new CartService(menu);
    private final DiscountService discounts = new DiscountService();
    private final OrderService orders = new OrderService(accounts, menu, cart, discounts);
    private final ReportService reports = new ReportService(accounts, orders);

    public CafeteriaService() { this(true); }

    /** demoData=false gives an empty system (no users, items or orders). */
    CafeteriaService(boolean demoData) {
        if (!demoData) return;
        accounts.add("Sara", "sara@mail.com", "Pass@123", "CUSTOMER");
        accounts.add("Admin", "admin@mail.com", "Admin@123", "ADMIN");
        menu.add("Chicken Sandwich", 5.00, 17);
        menu.add("Coffee", 2.50, 10);
        menu.add("Juice", 1.50, 0);
        orders.add(new Order(501, "sara@mail.com", Map.of(1, 3), 15.00));
    }

    // Accounts
    public String register(String name, String email, String password) {
        return keepingCartForSameUser(() -> accounts.register(name, email, password));
    }
    public String login(String email, String password) {
        return keepingCartForSameUser(() -> accounts.login(email, password));
    }
    public String changePassword(String current, String next, String confirm) {
        return accounts.changePassword(current, next, confirm);
    }
    public void logout() {
        accounts.setSignedInEmail(null);
        cart.clear();
        discounts.clear();
    }
    public boolean isSignedIn() { return accounts.isSignedIn(); }
    public String getSignedInEmail() { return accounts.signedInEmail(); }
    public void setSignedInEmail(String email) { accounts.setSignedInEmail(email); }

    /** A different user must not inherit the previous user's cart or discount code. */
    private String keepingCartForSameUser(Supplier<String> signIn) {
        String before = accounts.signedInEmail();
        String result = signIn.get();
        if (!Objects.equals(before, accounts.signedInEmail())) {
            if (before != null) cart.clear();
            discounts.clear();
        }
        return result;
    }

    // Menu
    public List<MenuItem> listMenu(int pageSize) { return menu.list(pageSize); }
    public String describeMenu(List<MenuItem> items) { return menu.describe(items); }
    public List<MenuItem> searchMenuItems(String keyword) { return menu.search(keyword); }
    public String addMenuItem(String name, double price) { return menu.addItem(name, price); }
    public String updateItemStock(int itemId, int quantity) { return menu.updateStock(itemId, quantity); }
    public String updateItemStock(int itemId, String quantity) {
        try {
            return menu.updateStock(itemId, Integer.parseInt(quantity.trim()));
        } catch (NumberFormatException ex) {
            return "Invalid stock quantity";
        }
    }
    public String deactivateMenuItem(int itemId, String reason) { return menu.deactivate(itemId, reason); }
    public Collection<MenuItem> allMenuItems() { return menu.all(); }

    // Cart and discounts
    public String addToCart(int itemId, int quantity) { return cart.add(itemId, quantity); }
    public String updateCartQuantity(int itemId, int quantity) { return cart.update(itemId, quantity); }
    public String removeFromCart(int itemId) { return cart.remove(itemId); }
    public double getCartSubtotal() { return cart.subtotal(); }
    public Map<Integer, Integer> getCart() { return cart.lines(); }
    public String calculateTotalWithDiscount(double subtotal) { return discounts.describeTotal(subtotal); }
    public String applyDiscountCode(String code, double subtotal) { return discounts.apply(code, subtotal); }

    // Orders
    public String placeOrder(String orderType) { return orders.place(orderType); }
    public String cancelOrder(int id) { return orders.cancel(id); }
    public String processPayment(int id, double paid) { return orders.pay(id, paid); }
    public List<Order> viewOrderHistory(int pageSize) { return orders.history(pageSize); }
    public String viewOrder(int id) { return orders.view(id); }
    public String describeOrder(Order order) { return orders.describe(order); }
    public String describeHistory(List<Order> list) { return orders.describe(list); }
    public String updateOrderStatus(int id, String newStatus, int preparationMinutes) {
        return orders.updateStatus(id, newStatus, preparationMinutes);
    }
    public String rateCompletedOrder(int id, int rating) { return orders.rate(id, rating); }
    public Collection<Order> allOrders() { return orders.all(); }

    // Reports
    public SalesReport viewSalesReport(LocalDate from, LocalDate to) { return reports.sales(from, to); }

    // Used by the database layer and test fixtures
    Collection<User> allUsers() { return accounts.all(); }
    void clearUsers() { accounts.clear(); }
    void clearPersistedData() {
        menu.clear();
        orders.clear();
    }
    void restoreUser(String name, String email, String password, String role) {
        accounts.add(name, email, password, role);
    }
    void restoreMenuItem(int id, String name, double price, int stock, boolean active) {
        menu.restore(id, name, price, stock, active);
    }
    void restoreOrder(int id, String email, Map<Integer, Integer> items, double total, String status,
                      Integer rating, int prep, LocalDate date, Instant createdAt) {
        Order order = new Order(id, email, items, total, date, createdAt);
        order.status = status;
        order.rating = rating;
        order.preparationMinutes = prep;
        orders.add(order);
    }
    void setOrderPayment(int id, String payment, String type) {
        Order order = orders.find(id);
        if (order != null) {
            order.paymentStatus = payment;
            order.type = type;
        }
    }
    void setOrderAgeMinutesForTest(int id, long minutes) {
        Order order = orders.find(id);
        if (order != null) order.createdAt = Instant.now().minus(Duration.ofMinutes(minutes));
    }
}
