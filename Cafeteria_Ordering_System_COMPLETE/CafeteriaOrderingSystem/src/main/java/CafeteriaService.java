import java.time.LocalDate;
import java.time.Instant;
import java.time.Duration;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.*;
import java.util.stream.Collectors;

/** Business-logic service implementing the 20 documented cafeteria requirements.
 * CafeteriaDatabase persists accounts, menu items, and order records. */
public class CafeteriaService {
    // Existing R1/R2/R8-R10 compatibility fields (also useful for isolated unit tests).
    String savedEmail = "sara@mail.com";
    String savedName = "Sara";

    public static final class User {
        public final String name, email, role;
        private String password;
        User(String name, String email, String password, String role) {
            this.name=name; this.email=email; this.password=password; this.role=role;
        }
        String passwordValue(){ return password; }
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
        Order(int id,String email,Map<Integer,Integer> items,double total){this(id,email,items,total,LocalDate.now(),Instant.now());}
        Order(int id,String email,Map<Integer,Integer> items,double total,LocalDate date){this(id,email,items,total,date,Instant.now());}
        Order(int id,String email,Map<Integer,Integer> items,double total,LocalDate date,Instant createdAt){this.id=id;customerEmail=email;this.items=new LinkedHashMap<>(items);this.total=total;this.date=date;this.createdAt=createdAt;}
    }
    public static final class SalesReport {
        public final int orderCount; public final double totalSales;
        SalesReport(int count,double total){orderCount=count;totalSales=round(total);}
        @Override public String toString(){return String.format(Locale.US,"Orders: %d, Total sales: %.2f JOD",orderCount,totalSales);}
    }

    private final Map<String,User> users = new LinkedHashMap<>();
    private final Map<Integer,MenuItem> menu = new LinkedHashMap<>();
    private final Map<Integer,Integer> cart = new LinkedHashMap<>();
    private final Map<Integer,Order> orders = new LinkedHashMap<>();
    private final Map<String,Double> discountCodes = new HashMap<>();
    private String signedInEmail = "sara@mail.com";
    private int nextItemId=1, nextOrderId=502;
    private String appliedCode="";

    public CafeteriaService(){
        users.put(savedEmail,new User(savedName,savedEmail,hashPassword("Pass@123"),"CUSTOMER"));
        users.put("admin@mail.com",new User("Admin","admin@mail.com",hashPassword("Admin@123"),"ADMIN"));
        addSeed("Chicken Sandwich",5.00,17); addSeed("Coffee",2.50,10); addSeed("Juice",1.50,0);
        discountCodes.put("SAVE10",0.10);
        Order seed=new Order(501,savedEmail,Map.of(1,3),15.00); orders.put(501,seed);
    }
    private static final int PASSWORD_ITERATIONS = 120_000;
    private static double round(double n){return Math.round(n*100.0)/100.0;}
    private static String hashPassword(String raw){
        try {
            byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
            PBEKeySpec spec=new PBEKeySpec(raw.toCharArray(),salt,PASSWORD_ITERATIONS,256);
            byte[] hash=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return "pbkdf2$"+PASSWORD_ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(hash);
        } catch(Exception ex){throw new IllegalStateException("Could not secure password",ex);}
    }
    private static boolean verifyPassword(String raw,String stored){
        try {
            String[] parts=stored.split("\\$");if(parts.length!=4||!"pbkdf2".equals(parts[0]))return false;
            int iterations=Integer.parseInt(parts[1]);byte[] salt=Base64.getDecoder().decode(parts[2]);byte[] expected=Base64.getDecoder().decode(parts[3]);
            PBEKeySpec spec=new PBEKeySpec(raw.toCharArray(),salt,iterations,expected.length*8);
            byte[] actual=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();spec.clearPassword();
            return MessageDigest.isEqual(expected,actual);
        } catch(Exception ex){return false;}
    }
    private void addSeed(String name,double price,int stock){menu.put(nextItemId,new MenuItem(nextItemId++,name,price,stock));}
    public void setSignedInEmail(String email){signedInEmail=email;}
    public String getSignedInEmail(){return signedInEmail;}
    public Collection<MenuItem> allMenuItems(){return Collections.unmodifiableCollection(menu.values());}
    Collection<User> allUsers(){return Collections.unmodifiableCollection(users.values());}
    public Collection<Order> allOrders(){return Collections.unmodifiableCollection(orders.values());}
    public Map<Integer,Integer> getCart(){return Collections.unmodifiableMap(cart);}
    // Database restoration hooks used by the desktop application.
    void clearPersistedData(){menu.clear();orders.clear();nextItemId=1;nextOrderId=1;}
    void clearUsers(){users.clear();}
    void restoreUser(String name,String email,String password,String role){String stored=password!=null&&password.startsWith("pbkdf2$")?password:hashPassword(password==null?"":password);users.put(email,new User(name,email,stored,role));}
    void restoreMenuItem(int id,String name,double price,int stock,boolean active){MenuItem m=new MenuItem(id,name,price,stock);m.active=active;menu.put(id,m);nextItemId=Math.max(nextItemId,id+1);}
    void restoreOrder(int id,String email,Map<Integer,Integer> items,double total,String status,Integer rating,int prep,LocalDate date,Instant createdAt){Order o=new Order(id,email,items,total,date,createdAt);o.status=status;o.rating=rating;o.preparationMinutes=prep;orders.put(id,o);nextOrderId=Math.max(nextOrderId,id+1);}
    void setOrderAgeMinutesForTest(int id,long minutes){Order o=orders.get(id);if(o!=null)o.createdAt=Instant.now().minus(Duration.ofMinutes(minutes));}

    // R1 — Registration
    public String register(String name,String email,String password){
        if(name==null||name.isBlank())return "Name is required";
        if(email==null||email.isBlank())return "Email is required";
        String key=email.trim().toLowerCase(Locale.ROOT);
        if(!key.matches("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$".toLowerCase(Locale.ROOT)))return "Invalid email format";
        if(password==null||password.length()<6)return "Password too short";
        if(password.length()>20)return "Password too long";
        if(users.containsKey(key))return "Email already registered";
        User u=new User(name.trim(),key,hashPassword(password),"CUSTOMER"); users.put(key,u);
        savedName=u.name;savedEmail=key;signedInEmail=key;return "Registration successful";
    }
    // R2 — Authentication
    public String login(String email,String password){
        if(email==null||email.isBlank()||password==null||password.isBlank())return "Email and password are required";
        User u=users.get(email.trim().toLowerCase(Locale.ROOT));
        if(u!=null&&verifyPassword(password,u.password)){signedInEmail=u.email;return "Login successful";}
        return "Invalid email or password";
    }
    private boolean isAdmin(){User u=users.get(signedInEmail);return u!=null&&"ADMIN".equals(u.role);}

    // R3 — Browse active menu items; page size 1..50.
    public List<MenuItem> listMenu(int pageSize){
        if(pageSize<1||pageSize>50)throw new IllegalArgumentException("Page size must be 1–50");
        return menu.values().stream().filter(x->x.active).limit(pageSize).collect(Collectors.toList());
    }
    // R4 — Add available item to cart, quantity 1..20.
    public String addToCart(int itemId,int quantity){
        MenuItem item=menu.get(itemId); if(item==null||!item.active||item.stock<=0)return "Item is unavailable";
        if(quantity<1||quantity>20)return "Quantity must be 1–20";
        if(!cart.containsKey(itemId)&&cart.size()>=50)return "Cart can contain at most 50 distinct items";
        int updated=cart.getOrDefault(itemId,0)+quantity;
        if(updated>20)return "Quantity must be 1–20";
        if(updated>item.stock)return "Insufficient stock";
        cart.put(itemId,updated);return "Item added to cart";
    }
    // R5 — Update quantity for an existing cart line.
    public String updateCartQuantity(int itemId,int quantity){
        if(!cart.containsKey(itemId))return "Cart item not found";
        if(quantity<1||quantity>20)return "Quantity must be 1–20";
        MenuItem item=menu.get(itemId);if(item==null||!item.isAvailable())return "Item is unavailable";
        if(quantity>item.stock)return "Insufficient stock";
        cart.put(itemId,quantity);return "Cart quantity updated";
    }
    // R6 — Remove cart line.
    public String removeFromCart(int itemId){if(cart.remove(itemId)==null)return "Cart item not found";return "Item removed from cart";}
    public double getCartSubtotal(){double total=0;for(var e:cart.entrySet()){MenuItem m=menu.get(e.getKey());if(m!=null)total+=m.price*e.getValue();}return round(total);}
    // R7 — Place Pickup or Dine-in order; clear cart only on success.
    public String placeOrder(String orderType){
        if(!"PICKUP".equalsIgnoreCase(orderType)&&!"DINE-IN".equalsIgnoreCase(orderType))return "Unsupported order type";
        if(cart.isEmpty())return "Cart is empty";
        for(var e:cart.entrySet()){MenuItem m=menu.get(e.getKey());if(m==null||!m.isAvailable()||m.stock<e.getValue())return "Cart contains unavailable item";}
        double subtotal=getCartSubtotal();double total=subtotal;
        if(!appliedCode.isEmpty())total=round(subtotal*(1-discountCodes.get(appliedCode)));
        Order o=new Order(nextOrderId++,signedInEmail,cart,total);orders.put(o.id,o);
        for(var e:cart.entrySet())menu.get(e.getKey()).stock-=e.getValue();
        cart.clear();appliedCode="";
        return "Order placed successfully: #"+o.id+", Total: "+String.format(Locale.US,"%.2f",o.total)+" JOD";
    }
    // R8 — Cancel pending order within five minutes.
    public String cancelOrder(int id){
        if(id<1)return "Invalid order ID";Order o=orders.get(id);
        if(o==null)return "Order not found";
        if(!o.customerEmail.equals(signedInEmail))return "Access denied";
        if("PREPARING".equals(o.status))return "Cannot cancel order after preparation started";
        if(!"PENDING".equals(o.status))return "Order cannot be cancelled";
        if(Duration.between(o.createdAt,Instant.now()).toMinutes()>5)return "Cancellation window expired";
        o.items.forEach((itemId,quantity)->{MenuItem item=menu.get(itemId);if(item!=null)item.stock+=quantity;});
        o.status="CANCELLED";return "Order cancelled successfully";
    }
    // R9 — 10% discount for subtotal >= 20.00.
    public String calculateTotalWithDiscount(double subtotal){if(!Double.isFinite(subtotal)||subtotal<=0)return "Invalid subtotal amount";double d=subtotal>=20?subtotal*.10:0;return String.format(Locale.US,"Discount: %.2f, Total: %.2f JOD",d,subtotal-d);}
    // R10 — Process payment.
    public String processPayment(int id,double paid){
        if(id<1)return "Invalid order ID";Order o=orders.get(id);
        if(o==null)return "Order not found";
        if("PAID".equals(o.status))return "Order is already paid";if(!"PENDING".equals(o.status))return "Order is not payable";
        if(!Double.isFinite(paid)||paid<=0)return "Invalid payment amount";if(paid<o.total)return "Insufficient payment amount";
        o.status="PAID";return String.format(Locale.US,"Payment successful, Change: %.2f",paid-o.total);
    }
    // R11 — Customer's own order history, newest first, page size 1..20.
    public List<Order> viewOrderHistory(int pageSize){if(pageSize<1||pageSize>20)throw new IllegalArgumentException("Page size must be 1–20");return orders.values().stream().filter(o->o.customerEmail.equals(signedInEmail)).sorted(Comparator.comparingInt((Order o)->o.id).reversed()).limit(pageSize).collect(Collectors.toList());}
    // R12 — Staff updates allowed lifecycle transitions and prep estimate 1..60.
    public String updateOrderStatus(int id,String newStatus,int preparationMinutes){
        if(!isStaff())return "Access denied";Order o=orders.get(id);if(o==null)return "Order not found";
        String target=newStatus==null?"":newStatus.toUpperCase(Locale.ROOT);
        if("PREPARING".equals(target)&&(preparationMinutes<1||preparationMinutes>60))return "Invalid preparation time";
        boolean valid=("PENDING".equals(o.status)&&"PREPARING".equals(target))||("PREPARING".equals(o.status)&&"READY".equals(target))||("READY".equals(o.status)&&"COMPLETED".equals(target));
        if(!valid)return "Invalid status transition";o.status=target;if("PREPARING".equals(target))o.preparationMinutes=preparationMinutes;return "Order status updated";
    }
    private boolean isStaff(){User u=users.get(signedInEmail);return u!=null&&("ADMIN".equals(u.role)||"STAFF".equals(u.role));}
    // R13 — Admin adds menu item, price 0.25..50.00.
    public String addMenuItem(String name,double price){if(!isAdmin())return "Access is denied";if(name==null||name.isBlank())return "Name is required";if(!Double.isFinite(price)||price<.25||price>50)return "Invalid price";if(menu.values().stream().anyMatch(m->m.name.equalsIgnoreCase(name.trim())))return "Item already exists";addSeed(name.trim(),round(price),10);return "Item added";}
    // R14 — Admin updates stock 0..500.
    public String updateItemStock(int itemId,int quantity){if(!isAdmin())return "Access is denied";MenuItem m=menu.get(itemId);if(m==null)return "Item not found";if(quantity<0||quantity>500)return "Invalid stock quantity";m.stock=quantity;return quantity==0?"Stock updated; item is sold out":"Stock updated";}
    // R15 — Customer rates own completed order once, rating 1..5.
    public String rateCompletedOrder(int id,int rating){Order o=orders.get(id);if(o==null)return "Order not found";if(!o.customerEmail.equals(signedInEmail))return "Access denied";if(!"COMPLETED".equals(o.status))return "Only completed orders can be rated";if(o.rating!=null)return "Order already rated";if(rating<1||rating>5)return "Rating must be 1–5";o.rating=rating;return "Thank you for your rating";}
    // R16 — Search active menu items by keyword length 2..30.
    public List<MenuItem> searchMenuItems(String keyword){if(keyword==null||keyword.trim().length()<2||keyword.trim().length()>30)throw new IllegalArgumentException("Keyword must be 2–30 characters");String q=keyword.trim().toLowerCase(Locale.ROOT);return menu.values().stream().filter(m->m.active&&m.name.toLowerCase(Locale.ROOT).contains(q)).collect(Collectors.toList());}
    // R17 — Admin deactivates active item with reason length 5..100.
    public String deactivateMenuItem(int itemId,String reason){if(!isAdmin())return "Access is denied";MenuItem m=menu.get(itemId);if(m==null)return "Item not found";if(!m.active)return "Item is already inactive";if(reason==null||reason.trim().length()<5||reason.trim().length()>100)return "Invalid reason";m.active=false;return "Item deactivated";}
    // R18 — Apply active SAVE10 code to subtotal 5..100.
    public String applyDiscountCode(String code,double subtotal){if(code==null||code.isBlank())return "Discount code is required";Double rate=discountCodes.get(code.trim().toUpperCase(Locale.ROOT));if(rate==null)return "Invalid discount code";if(!"SAVE10".equalsIgnoreCase(code.trim()))return "Code has expired";if(subtotal<5||subtotal>100||!Double.isFinite(subtotal))return "Subtotal not eligible";appliedCode=code.trim().toUpperCase(Locale.ROOT);return String.format(Locale.US,"Discount applied. Total: %.2f JOD",subtotal*(1-rate));}
    // R19 — Change password with current/new/confirmation validation.
    public String changePassword(String current,String next,String confirm){User u=users.get(signedInEmail);if(u==null)return "Please log in";if(current==null||!verifyPassword(current,u.password))return "Current password is incorrect";if(next==null||next.length()<6)return "Password too short";if(next.length()>20)return "Password too long";if(next.equals(current))return "New password must be different";if(!next.equals(confirm))return "Passwords do not match";u.password=hashPassword(next);return "Password changed successfully";}
    // R20 — Admin sales report for inclusive period 1..31 days.
    public SalesReport viewSalesReport(LocalDate from,LocalDate to){if(!isAdmin())throw new SecurityException("Access is denied");if(from==null||to==null||to.isBefore(from))throw new IllegalArgumentException("Invalid period");long days=java.time.temporal.ChronoUnit.DAYS.between(from,to)+1;if(days<1||days>31)throw new IllegalArgumentException("Invalid period");List<Order> done=orders.values().stream().filter(o->"COMPLETED".equals(o.status)&&!o.date.isBefore(from)&&!o.date.isAfter(to)).toList();return new SalesReport(done.size(),done.stream().mapToDouble(o->o.total).sum());}
}
