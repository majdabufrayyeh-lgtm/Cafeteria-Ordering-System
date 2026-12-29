import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** One test per test-case ID in the requirements document. */
@DisplayName("Requirements R1-R20")
class RequirementsTest {
    @Nested @DisplayName("R1 Registration")
    class R1_Registration {
        @Test void TC1_EP_1() {
            CafeteriaService s = empty();
            assertEquals("Registration successful", s.register("Sara", "sara@mail.com", "Pass@123"));
        }
        @Test void TC1_EP_2() {
            CafeteriaService s = empty();
            assertEquals("Password too short", s.register("Sara", "sara@mail.com", "123"));
        }
        @Test void TC1_EP_3() {
            CafeteriaService s = empty();
            assertEquals("Password too long", s.register("Sara", "sara@mail.com", "Pass@1234567890123456"));
        }
        @Test void TC1_EP_4() {
            CafeteriaService s = empty();
            assertEquals("Name is required", s.register("", "sara@mail.com", "Pass@123"));
        }
        @Test void TC1_BVA_1() {
            CafeteriaService s = empty();
            assertEquals("Password too short", s.register("Sara", "sara@mail.com", "12345"));
        }
        @Test void TC1_BVA_2() {
            CafeteriaService s = empty();
            assertEquals("Registration successful", s.register("Sara", "sara@mail.com", "123456"));
        }
        @Test void TC1_BVA_3() {
            CafeteriaService s = empty();
            assertEquals("Registration successful", s.register("Sara", "sara@mail.com", "12345678901234567890"));
        }
        @Test void TC1_BVA_4() {
            CafeteriaService s = empty();
            assertEquals("Password too long", s.register("Sara", "sara@mail.com", "123456789012345678901"));
        }
        @Test void TC1_ST_1() {
            CafeteriaService s = empty();
            assertEquals("Registration successful", s.register("Sara", "sara@mail.com", "Pass@123"));
        }
        @Test void TC1_ST_2() {
            CafeteriaService s = empty();
            assertEquals("Password too short", s.register("Sara", "sara@mail.com", "123"));
        }
        @Test void TC1_BR_1() {
            CafeteriaService s = empty();
            assertEquals("Registration successful", s.register("Sara", "sara@mail.com", "Pass@123"));
        }
        @Test void TC1_BR_2() {
            CafeteriaService s = empty();
            assertEquals("Password too short", s.register("Sara", "sara@mail.com", "123"));
        }
        @Test void TC1_BR_3() {
            CafeteriaService s = empty();
            assertEquals("Password too long", s.register("Sara", "sara@mail.com", "Pass@1234567890123456"));
        }
    }

    @Nested @DisplayName("R2 Login")
    class R2_Login {
        @Test void TC2_EP_1() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Login successful", s.login("sara@mail.com", "Pass@123"));
        }
        @Test void TC2_EP_2() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Invalid email or password", s.login("unknown@mail.com", "Pass@123"));
        }
        @Test void TC2_EP_3() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Invalid email or password", s.login("sara@mail.com", "WrongPass"));
        }
        @Test void TC2_EP_4() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Email and password are required", s.login("", "Pass@123"));
        }
        @Test void TC2_BVA_1() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Invalid email or password", s.login("sara@mail.com", "12345"));
        }
        @Test void TC2_BVA_2() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "123456"); s.logout();
            assertEquals("Login successful", s.login("sara@mail.com", "123456"));
        }
        @Test void TC2_BVA_3() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123456789012345"); s.logout();
            assertEquals("Login successful", s.login("sara@mail.com", "Pass@123456789012345"));
        }
        @Test void TC2_BVA_4() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Invalid email or password", s.login("sara@mail.com", "Pass@1234567890123456"));
        }
        @Test void TC2_ST_1() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Login successful", s.login("sara@mail.com", "Pass@123"));
        }
        @Test void TC2_ST_2() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Invalid email or password", s.login("sara@mail.com", "123"));
        }
        @Test void TC2_BR_1() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Login successful", s.login("sara@mail.com", "Pass@123"));
        }
        @Test void TC2_BR_2() {
            CafeteriaService s = empty(); s.register("Sara", "sara@mail.com", "Pass@123"); s.logout();
            assertEquals("Invalid email or password", s.login("sara@mail.com", "WrongPass"));
        }
    }

    @Nested @DisplayName("R3 BrowseMenu")
    class R3_BrowseMenu {
        @Test void TC3_EP_1() {
            CafeteriaService s = shop(); item(s, 3).stock = 5;
            assertEquals("Chicken Sandwich 5.00 JOD (Available); Coffee 2.50 JOD (Available); Juice 1.50 JOD (Available)", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_EP_2() {
            CafeteriaService s = shop(); item(s, 2).stock = 0;
            assertEquals("Coffee 2.50 JOD (Sold out) / Item is unavailable", only(s, "Coffee") + " / " + s.addToCart(2, 1));
        }
        @Test void TC3_EP_3() {
            CafeteriaService s = shop(); hidden(s);
            assertEquals("Chicken Sandwich 5.00 JOD (Available); Coffee 2.50 JOD (Available); Juice 1.50 JOD (Sold out)", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_EP_4() {
            CafeteriaService s = shop(); s.allMenuItems().forEach(x -> x.active = false);
            assertEquals("No items available", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Page size must be 1–50", error(() -> s.listMenu(0)));
        }
        @Test void TC3_BVA_4() {
            CafeteriaService s = shop();
            assertEquals("Page size must be 1–50", error(() -> s.listMenu(51)));
        }
        @Test void TC3_BVA_2() {
            CafeteriaService s = shop();
            assertEquals("Chicken Sandwich 5.00 JOD (Available)", s.describeMenu(s.listMenu(1)));
        }
        @Test void TC3_BVA_3() {
            CafeteriaService s = shop();
            assertEquals("Chicken Sandwich 5.00 JOD (Available); Coffee 2.50 JOD (Available); Juice 1.50 JOD (Sold out)", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_ST_1() {
            CafeteriaService s = shop();
            assertEquals("Chicken Sandwich 5.00 JOD (Available); Coffee 2.50 JOD (Available); Juice 1.50 JOD (Sold out)", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_ST_2() {
            CafeteriaService s = empty();
            assertEquals("No items available", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_BR_1() {
            CafeteriaService s = shop();
            assertEquals("Chicken Sandwich 5.00 JOD (Available)", only(s, "Chicken Sandwich"));
        }
        @Test void TC3_BR_2() {
            CafeteriaService s = shop(); hidden(s);
            assertEquals("Chicken Sandwich 5.00 JOD (Available); Coffee 2.50 JOD (Available); Juice 1.50 JOD (Sold out)", s.describeMenu(s.listMenu(50)));
        }
        @Test void TC3_BR_3() {
            CafeteriaService s = shop();
            assertEquals("Chicken Sandwich 5.00 JOD (Available)", only(s, "Chicken Sandwich"));
        }
        @Test void TC3_BR_4() {
            CafeteriaService s = shop(); item(s, 2).stock = 0;
            assertEquals("Coffee 2.50 JOD (Sold out)", only(s, "Coffee"));
        }
    }

    @Nested @DisplayName("R4 AddToCart")
    class R4_AddToCart {
        @Test void TC4_EP_1() {
            CafeteriaService s = shop();
            assertEquals("Item added to cart, subtotal 10.00", s.addToCart(1, 2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC4_EP_2() {
            CafeteriaService s = shop();
            assertEquals("Item is unavailable, cart lines 0", s.addToCart(3, 1) + ", cart lines " + s.getCart().size());
        }
        @Test void TC4_EP_3() {
            CafeteriaService s = shop();
            assertEquals("Quantity must be 1–20", s.addToCart(1, 0));
        }
        @Test void TC4_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Quantity must be 1–20", s.addToCart(1, 21));
        }
        @Test void TC4_BVA_1() {
            CafeteriaService s = shop(); item(s, 1).stock = 50;
            assertEquals("Quantity must be 1–20", s.addToCart(1, 0));
        }
        @Test void TC4_BVA_2() {
            CafeteriaService s = shop(); item(s, 1).stock = 50;
            assertEquals("Item added to cart", s.addToCart(1, 1));
        }
        @Test void TC4_BVA_3() {
            CafeteriaService s = shop(); item(s, 1).stock = 50;
            assertEquals("Item added to cart", s.addToCart(1, 20));
        }
        @Test void TC4_BVA_4() {
            CafeteriaService s = shop(); item(s, 1).stock = 50;
            assertEquals("Quantity must be 1–20", s.addToCart(1, 21));
        }
        @Test void TC4_ST_1() {
            CafeteriaService s = shop();
            assertEquals("Item added to cart, subtotal 10.00", s.addToCart(1, 2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC4_ST_2() {
            CafeteriaService s = shop();
            assertEquals("Item is unavailable, cart lines 0", s.addToCart(3, 1) + ", cart lines " + s.getCart().size());
        }
        @Test void TC4_BR_1() {
            CafeteriaService s = shop();
            assertEquals("Item added to cart", s.addToCart(1, 2));
        }
        @Test void TC4_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Item is unavailable", s.addToCart(3, 1));
        }
        @Test void TC4_BR_3() {
            CafeteriaService s = shop();
            assertEquals("Quantity must be 1–20", s.addToCart(1, 0));
        }
        @Test void TC4_BR_4() {
            CafeteriaService s = shop();
            assertEquals("Quantity must be 1–20", s.addToCart(1, 21));
        }
    }

    @Nested @DisplayName("R5 UpdateCart")
    class R5_UpdateCart {
        @Test void TC5_EP_1() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart quantity updated, quantity 3, subtotal 7.50", s.updateCartQuantity(2, 3) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_EP_2() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart item not found, quantity 2, subtotal 5.00", s.updateCartQuantity(999, 3) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_EP_3() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Quantity must be 1–20, quantity 2, subtotal 5.00", s.updateCartQuantity(2, 0) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_EP_4() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Quantity must be 1–20, quantity 2, subtotal 5.00", s.updateCartQuantity(2, 21) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_BVA_1() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Quantity must be 1–20, quantity 2, subtotal 5.00", s.updateCartQuantity(2, 0) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_BVA_2() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart quantity updated, quantity 1, subtotal 2.50", s.updateCartQuantity(2, 1) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_BVA_3() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart quantity updated, quantity 20, subtotal 50.00", s.updateCartQuantity(2, 20) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_BVA_4() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Quantity must be 1–20, quantity 2, subtotal 5.00", s.updateCartQuantity(2, 21) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_ST_1() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart quantity updated, quantity 3, subtotal 7.50", s.updateCartQuantity(2, 3) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_ST_2() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart item not found, quantity 2, subtotal 5.00", s.updateCartQuantity(999, 3) + ", quantity " + s.getCart().get(2) + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC5_BR_1() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart quantity updated", s.updateCartQuantity(2, 3));
        }
        @Test void TC5_BR_2() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart item not found", s.updateCartQuantity(999, 3));
        }
        @Test void TC5_BR_3() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Cart quantity updated / Cart quantity updated", s.updateCartQuantity(2, 1) + " / " + s.updateCartQuantity(2, 20));
        }
        @Test void TC5_BR_4() {
            CafeteriaService s = shop(); item(s, 2).stock = 50; s.addToCart(2, 2);
            assertEquals("Quantity must be 1–20 / Quantity must be 1–20", s.updateCartQuantity(2, 0) + " / " + s.updateCartQuantity(2, 21));
        }
    }

    @Nested @DisplayName("R6 RemoveFromCart")
    class R6_RemoveFromCart {
        @Test void TC6_EP_1() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Item removed from cart, lines 1, subtotal 5.00", s.removeFromCart(2) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC6_EP_2() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Cart item not found, lines 2, subtotal 7.50", s.removeFromCart(999) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC6_EP_3() {
            CafeteriaService s = shop(); s.addToCart(2, 1);
            assertEquals("Item removed from cart, lines 0, subtotal 0.00", s.removeFromCart(2) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC6_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Cart is empty", s.removeFromCart(2));
        }
        @Test void TC6_BVA_2() {
            CafeteriaService s = shop(); s.addToCart(2, 1);
            assertEquals("Item removed from cart, lines 0, subtotal 0.00", s.removeFromCart(2) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC6_BVA_3() {
            CafeteriaService s = withItems(51); fill(s, 50);
            assertEquals("Item removed from cart, lines 49", s.removeFromCart(10) + ", lines " + s.getCart().size());
        }
        @Test void TC6_BVA_4() {
            CafeteriaService s = withItems(51); fill(s, 50);
            assertEquals("Cart can contain at most 50 distinct items, lines 50", s.addToCart(51, 1) + ", lines " + s.getCart().size());
        }
        @Test void TC6_ST_1() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Item removed from cart", s.removeFromCart(2));
        }
        @Test void TC6_ST_2() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Cart item not found, lines 2, subtotal 7.50", s.removeFromCart(999) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC6_BR_1() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Item removed from cart", s.removeFromCart(2));
        }
        @Test void TC6_BR_2() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Cart item not found", s.removeFromCart(999));
        }
        @Test void TC6_BR_3() {
            CafeteriaService s = shop(); s.addToCart(1, 1); s.addToCart(2, 1);
            assertEquals("Item removed from cart, lines 1, subtotal 5.00", s.removeFromCart(2) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
        @Test void TC6_BR_4() {
            CafeteriaService s = shop(); s.addToCart(2, 1);
            assertEquals("Item removed from cart, lines 0, subtotal 0.00", s.removeFromCart(2) + ", lines " + s.getCart().size() + ", subtotal " + money(s.getCartSubtotal()));
        }
    }

    @Nested @DisplayName("R7 PlaceOrder")
    class R7_PlaceOrder {
        @Test void TC7_EP_1() {
            CafeteriaService s = shop(); s.addToCart(1, 2);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 10.00 JOD, lines 0", s.placeOrder("PICKUP") + ", lines " + s.getCart().size());
        }
        @Test void TC7_EP_2() {
            CafeteriaService s = shop(); s.addToCart(2, 1);
            assertEquals("Order placed successfully: #502 (DINE-IN), Total: 2.50 JOD", s.placeOrder("DINE-IN"));
        }
        @Test void TC7_EP_3() {
            CafeteriaService s = shop();
            assertEquals("Cart is empty", s.placeOrder("PICKUP"));
        }
        @Test void TC7_EP_4() {
            CafeteriaService s = shop(); s.addToCart(2, 1); item(s, 2).stock = 0;
            assertEquals("Cart contains unavailable item: Coffee", s.placeOrder("PICKUP"));
        }
        @Test void TC7_EP_5() {
            CafeteriaService s = shop(); s.addToCart(1, 2);
            assertEquals("Unsupported order type", s.placeOrder("Delivery"));
        }
        @Test void TC7_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Cart is empty", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BVA_2() {
            CafeteriaService s = shop(); s.addToCart(2, 1);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 2.50 JOD", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BVA_3() {
            CafeteriaService s = withItems(51); fill(s, 50);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 40.50 JOD", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BVA_4() {
            CafeteriaService s = withItems(51); fill(s, 50);
            assertEquals("Cart can contain at most 50 distinct items", s.addToCart(51, 1));
        }
        @Test void TC7_ST_1() {
            CafeteriaService s = shop(); s.addToCart(1, 2);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 10.00 JOD, lines 0", s.placeOrder("PICKUP") + ", lines " + s.getCart().size());
        }
        @Test void TC7_ST_2() {
            CafeteriaService s = shop(); s.addToCart(2, 1); item(s, 2).stock = 0;
            assertEquals("Cart contains unavailable item: Coffee, lines 1", s.placeOrder("PICKUP") + ", lines " + s.getCart().size());
        }
        @Test void TC7_BR_1() {
            CafeteriaService s = shop(); s.addToCart(1, 2);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 10.00 JOD", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Cart is empty", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BR_3() {
            CafeteriaService s = shop(); s.addToCart(1, 2);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 10.00 JOD", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BR_4() {
            CafeteriaService s = shop(); s.addToCart(2, 1); item(s, 2).stock = 0;
            assertEquals("Cart contains unavailable item: Coffee", s.placeOrder("PICKUP"));
        }
        @Test void TC7_BR_5() {
            CafeteriaService s = shop(); s.addToCart(1, 2);
            assertEquals("Order placed successfully: #502 (PICKUP), Total: 10.00 JOD / Unsupported order type", s.placeOrder("PICKUP") + " / " + s.placeOrder("Delivery"));
        }
    }

    @Nested @DisplayName("R8 CancelOrder")
    class R8_CancelOrder {
        @Test void TC8_EP_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(501, 2);
            assertEquals("Order cancelled successfully", s.cancelOrder(501));
        }
        @Test void TC8_EP_2() {
            CafeteriaService s = shop(); order(s, 502, "PREPARING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(502, 2);
            assertEquals("Cannot cancel order after preparation started", s.cancelOrder(502));
        }
        @Test void TC8_EP_3() {
            CafeteriaService s = shop(); order(s, 503, "COMPLETED", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(503, 2);
            assertEquals("Order cannot be cancelled", s.cancelOrder(503));
        }
        @Test void TC8_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Order not found", s.cancelOrder(999));
        }
        @Test void TC8_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Invalid order ID", s.cancelOrder(0));
        }
        @Test void TC8_BVA_2() {
            CafeteriaService s = shop(); order(s, 1, "PENDING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(1, 2);
            assertEquals("Order cancelled successfully", s.cancelOrder(1));
        }
        @Test void TC8_BVA_3() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(501, 5);
            assertEquals("Order cancelled successfully", s.cancelOrder(501));
        }
        @Test void TC8_BVA_4() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(501, 6);
            assertEquals("Cancellation window expired", s.cancelOrder(501));
        }
        @Test void TC8_ST_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(501, 2);
            assertEquals("Order cancelled successfully", s.cancelOrder(501));
        }
        @Test void TC8_ST_2() {
            CafeteriaService s = shop();
            assertEquals("Order not found", s.cancelOrder(999));
        }
        @Test void TC8_BR_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(501, 2);
            assertEquals("Order cancelled successfully", s.cancelOrder(501));
        }
        @Test void TC8_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Order not found", s.cancelOrder(999));
        }
        @Test void TC8_BR_3() {
            CafeteriaService s = shop(); order(s, 502, "PREPARING", 5.00, LocalDate.now()); s.setOrderAgeMinutesForTest(502, 2);
            assertEquals("Cannot cancel order after preparation started", s.cancelOrder(502));
        }
    }

    @Nested @DisplayName("R9 OrderDiscount")
    class R9_OrderDiscount {
        @Test void TC9_EP_1() {
            CafeteriaService s = shop();
            assertEquals("Discount: 2.50, Total: 22.50 JOD", s.calculateTotalWithDiscount(25));
        }
        @Test void TC9_EP_2() {
            CafeteriaService s = shop();
            assertEquals("Discount: 0.00, Total: 12.00 JOD", s.calculateTotalWithDiscount(12));
        }
        @Test void TC9_EP_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid subtotal amount", s.calculateTotalWithDiscount(-5));
        }
        @Test void TC9_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Discount: 0.00, Total: 19.99 JOD", s.calculateTotalWithDiscount(19.99));
        }
        @Test void TC9_BVA_2() {
            CafeteriaService s = shop();
            assertEquals("Discount: 2.00, Total: 18.00 JOD", s.calculateTotalWithDiscount(20));
        }
        @Test void TC9_BVA_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid subtotal amount", s.calculateTotalWithDiscount(0));
        }
        @Test void TC9_BVA_4() {
            CafeteriaService s = shop();
            assertEquals("Discount: 0.00, Total: 0.01 JOD", s.calculateTotalWithDiscount(0.01));
        }
        @Test void TC9_ST_1() {
            CafeteriaService s = shop();
            assertEquals("Discount: 3.00, Total: 27.00 JOD", s.calculateTotalWithDiscount(30));
        }
        @Test void TC9_ST_2() {
            CafeteriaService s = shop();
            assertEquals("Discount: 0.00, Total: 10.00 JOD", s.calculateTotalWithDiscount(10));
        }
        @Test void TC9_BR_1() {
            CafeteriaService s = shop();
            assertEquals("Discount: 2.00, Total: 18.00 JOD", s.calculateTotalWithDiscount(20));
        }
        @Test void TC9_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Discount: 0.00, Total: 15.00 JOD", s.calculateTotalWithDiscount(15));
        }
        @Test void TC9_BR_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid subtotal amount", s.calculateTotalWithDiscount(0));
        }
    }

    @Nested @DisplayName("R10 Payment")
    class R10_Payment {
        @Test void TC10_EP_1() {
            CafeteriaService s = shop();
            assertEquals("Payment successful, Change: 5.00", s.processPayment(501, 20));
        }
        @Test void TC10_EP_2() {
            CafeteriaService s = shop();
            assertEquals("Insufficient payment amount", s.processPayment(501, 10));
        }
        @Test void TC10_EP_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid payment amount", s.processPayment(501, -5));
        }
        @Test void TC10_EP_4() {
            CafeteriaService s = shop(); s.processPayment(501, 15);
            assertEquals("Order is already paid", s.processPayment(501, 15));
        }
        @Test void TC10_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Insufficient payment amount", s.processPayment(501, 14.99));
        }
        @Test void TC10_BVA_2() {
            CafeteriaService s = shop();
            assertEquals("Payment successful, Change: 0.00", s.processPayment(501, 15));
        }
        @Test void TC10_BVA_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid payment amount", s.processPayment(501, 0));
        }
        @Test void TC10_BVA_4() {
            CafeteriaService s = shop();
            assertEquals("Payment successful, Change: 0.01", s.processPayment(501, 15.01));
        }
        @Test void TC10_ST_1() {
            CafeteriaService s = shop();
            assertEquals("Payment successful, Change: 5.00", s.processPayment(501, 20));
        }
        @Test void TC10_ST_2() {
            CafeteriaService s = shop();
            assertEquals("Insufficient payment amount", s.processPayment(501, 10));
        }
        @Test void TC10_BR_1() {
            CafeteriaService s = shop();
            assertEquals("Payment successful, Change: 0.00", s.processPayment(501, 15));
        }
        @Test void TC10_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Insufficient payment amount", s.processPayment(501, 10));
        }
        @Test void TC10_BR_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid payment amount", s.processPayment(501, 0));
        }
    }

    @Nested @DisplayName("R11 OrderHistory")
    class R11_OrderHistory {
        @Test void TC11_EP_1() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("503, 502, 501", ids(s.viewOrderHistory(20)));
        }
        @Test void TC11_EP_2() {
            CafeteriaService s = empty(); s.register("New", "new@mail.com", "Pass123");
            assertEquals("No orders yet", s.describeHistory(s.viewOrderHistory(20)));
        }
        @Test void TC11_EP_3() {
            CafeteriaService s = shop(); s.logout();
            assertEquals("Please log in", error(() -> s.viewOrderHistory(20)));
        }
        @Test void TC11_EP_4() {
            CafeteriaService s = shop(); s.register("Other", "other@mail.com", "Pass123");
            assertEquals("Access denied", s.viewOrder(501));
        }
        @Test void TC11_BVA_1() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("Page size must be 1–20", error(() -> s.viewOrderHistory(0)));
        }
        @Test void TC11_BVA_2() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("503", ids(s.viewOrderHistory(1)));
        }
        @Test void TC11_BVA_3() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("503, 502, 501", ids(s.viewOrderHistory(20)));
        }
        @Test void TC11_BVA_4() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("Page size must be 1–20", error(() -> s.viewOrderHistory(21)));
        }
        @Test void TC11_ST_1() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("503, 502, 501", ids(s.viewOrderHistory(20)));
        }
        @Test void TC11_ST_2() {
            CafeteriaService s = empty(); s.register("New", "new@mail.com", "Pass123");
            assertEquals("No orders yet", s.describeHistory(s.viewOrderHistory(20)));
        }
        @Test void TC11_BR_1() {
            CafeteriaService s = shop(); order(s, 502, "COMPLETED", 7.50, LocalDate.now()); order(s, 503, "PENDING", 2.50, LocalDate.now());
            assertEquals("503, 502, 501", ids(s.viewOrderHistory(20)));
        }
        @Test void TC11_BR_2() {
            CafeteriaService s = empty(); s.register("New", "new@mail.com", "Pass123");
            assertEquals("No orders yet", s.describeHistory(s.viewOrderHistory(20)));
        }
        @Test void TC11_BR_3() {
            CafeteriaService s = shop(); s.logout();
            assertEquals("Please log in", error(() -> s.viewOrderHistory(20)));
        }
    }

    @Nested @DisplayName("R12 OrderStatus")
    class R12_OrderStatus {
        @Test void TC12_EP_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 10));
        }
        @Test void TC12_EP_2() {
            CafeteriaService s = shop(); order(s, 502, "PREPARING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order status updated", s.updateOrderStatus(502, "READY", 0));
        }
        @Test void TC12_EP_3() {
            CafeteriaService s = shop(); order(s, 503, "COMPLETED", 5.00, LocalDate.now()); admin(s);
            assertEquals("Invalid status transition", s.updateOrderStatus(503, "PREPARING", 10));
        }
        @Test void TC12_EP_4() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order not found", s.updateOrderStatus(999, "PREPARING", 10));
        }
        @Test void TC12_BVA_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Invalid preparation time", s.updateOrderStatus(501, "PREPARING", 0));
        }
        @Test void TC12_BVA_2() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 1));
        }
        @Test void TC12_BVA_3() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 60));
        }
        @Test void TC12_BVA_4() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Invalid preparation time", s.updateOrderStatus(501, "PREPARING", 61));
        }
        @Test void TC12_ST_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 15));
        }
        @Test void TC12_ST_2() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order not found", s.updateOrderStatus(999, "PREPARING", 15));
        }
        @Test void TC12_BR_1() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 10));
        }
        @Test void TC12_BR_2() {
            CafeteriaService s = shop(); order(s, 501, "PENDING", 5.00, LocalDate.now()); admin(s);
            assertEquals("Order not found", s.updateOrderStatus(999, "PREPARING", 10));
        }
        @Test void TC12_BR_3() {
            CafeteriaService s = shop(); order(s, 503, "COMPLETED", 5.00, LocalDate.now()); admin(s);
            assertEquals("Invalid status transition", s.updateOrderStatus(503, "PREPARING", 10));
        }
    }

    @Nested @DisplayName("R13 AddMenuItem")
    class R13_AddMenuItem {
        @Test void TC13_EP_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item added", s.addMenuItem("Falafel Wrap", 1.5));
        }
        @Test void TC13_EP_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item already exists", s.addMenuItem("Juice", 1.0));
        }
        @Test void TC13_EP_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Name is required", s.addMenuItem("", 1.5));
        }
        @Test void TC13_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Access is denied", s.addMenuItem("Falafel Wrap", 1.5));
        }
        @Test void TC13_BVA_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid price", s.addMenuItem("Tea", 0.24));
        }
        @Test void TC13_BVA_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item added", s.addMenuItem("Tea", 0.25));
        }
        @Test void TC13_BVA_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item added", s.addMenuItem("Tea", 50.0));
        }
        @Test void TC13_BVA_4() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid price", s.addMenuItem("Tea", 50.01));
        }
        @Test void TC13_ST_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item added", s.addMenuItem("Falafel Wrap", 1.5));
        }
        @Test void TC13_ST_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item already exists", s.addMenuItem("Juice", 1.0));
        }
        @Test void TC13_BR_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item added", s.addMenuItem("Falafel Wrap", 1.5));
        }
        @Test void TC13_BR_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item already exists", s.addMenuItem("Juice", 1.0));
        }
        @Test void TC13_BR_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid price", s.addMenuItem("Tea", 0.0));
        }
    }

    @Nested @DisplayName("R14 UpdateStock")
    class R14_UpdateStock {
        @Test void TC14_EP_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated", s.updateItemStock(2, 40));
        }
        @Test void TC14_EP_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated; item is sold out", s.updateItemStock(2, 0));
        }
        @Test void TC14_EP_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item not found", s.updateItemStock(999, 10));
        }
        @Test void TC14_EP_4() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid stock quantity", s.updateItemStock(2, "2.5"));
        }
        @Test void TC14_BVA_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid stock quantity", s.updateItemStock(2, -1));
        }
        @Test void TC14_BVA_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated; item is sold out", s.updateItemStock(2, 0));
        }
        @Test void TC14_BVA_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated", s.updateItemStock(2, 500));
        }
        @Test void TC14_BVA_4() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid stock quantity", s.updateItemStock(2, 501));
        }
        @Test void TC14_ST_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated", s.updateItemStock(2, 40));
        }
        @Test void TC14_ST_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated; item is sold out", s.updateItemStock(2, 0));
        }
        @Test void TC14_BR_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated", s.updateItemStock(2, 40));
        }
        @Test void TC14_BR_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Stock updated; item is sold out", s.updateItemStock(2, 0));
        }
        @Test void TC14_BR_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item not found", s.updateItemStock(999, 10));
        }
    }

    @Nested @DisplayName("R15 RateOrder")
    class R15_RateOrder {
        @Test void TC15_EP_1() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Thank you for your rating", s.rateCompletedOrder(501, 4));
        }
        @Test void TC15_EP_2() {
            CafeteriaService s = shop(); order(s, 502, "PREPARING", 5.00, LocalDate.now());
            assertEquals("Only completed orders can be rated", s.rateCompletedOrder(502, 4));
        }
        @Test void TC15_EP_3() {
            CafeteriaService s = shop(); order(s, 503, "COMPLETED", 5.00, LocalDate.now()); s.rateCompletedOrder(503, 4);
            assertEquals("Order already rated", s.rateCompletedOrder(503, 5));
        }
        @Test void TC15_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Order not found", s.rateCompletedOrder(999, 4));
        }
        @Test void TC15_BVA_1() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Rating must be 1–5", s.rateCompletedOrder(501, 0));
        }
        @Test void TC15_BVA_2() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Thank you for your rating", s.rateCompletedOrder(501, 1));
        }
        @Test void TC15_BVA_3() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Thank you for your rating", s.rateCompletedOrder(501, 5));
        }
        @Test void TC15_BVA_4() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Rating must be 1–5", s.rateCompletedOrder(501, 6));
        }
        @Test void TC15_ST_1() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Thank you for your rating", s.rateCompletedOrder(501, 4));
        }
        @Test void TC15_ST_2() {
            CafeteriaService s = shop(); order(s, 502, "PREPARING", 5.00, LocalDate.now());
            assertEquals("Only completed orders can be rated", s.rateCompletedOrder(502, 4));
        }
        @Test void TC15_BR_1() {
            CafeteriaService s = shop(); order(s, 501, "COMPLETED", 5.00, LocalDate.now());
            assertEquals("Thank you for your rating", s.rateCompletedOrder(501, 4));
        }
        @Test void TC15_BR_2() {
            CafeteriaService s = shop(); order(s, 502, "PREPARING", 5.00, LocalDate.now());
            assertEquals("Only completed orders can be rated", s.rateCompletedOrder(502, 4));
        }
        @Test void TC15_BR_3() {
            CafeteriaService s = shop(); order(s, 503, "COMPLETED", 5.00, LocalDate.now()); s.rateCompletedOrder(503, 4);
            assertEquals("Order already rated", s.rateCompletedOrder(503, 5));
        }
    }

    @Nested @DisplayName("R16 SearchMenu")
    class R16_SearchMenu {
        @Test void TC16_EP_1() {
            CafeteriaService s = shop();
            assertEquals("Coffee 2.50 JOD (Available)", search(s, "Coffee"));
        }
        @Test void TC16_EP_2() {
            CafeteriaService s = shop();
            assertEquals("No matching items", search(s, "Pizza"));
        }
        @Test void TC16_EP_3() {
            CafeteriaService s = shop(); hidden(s);
            assertEquals("No matching items", search(s, "Hidden"));
        }
        @Test void TC16_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Keyword must be 2–30 characters", search(s, ""));
        }
        @Test void TC16_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Keyword must be 2–30 characters", search(s, "C"));
        }
        @Test void TC16_BVA_2() {
            CafeteriaService s = shop();
            assertEquals("Coffee 2.50 JOD (Available)", search(s, "Co"));
        }
        @Test void TC16_BVA_3() {
            CafeteriaService s = shop();
            assertEquals("No matching items", search(s, "a".repeat(30)));
        }
        @Test void TC16_BVA_4() {
            CafeteriaService s = shop();
            assertEquals("Keyword must be 2–30 characters", search(s, "a".repeat(31)));
        }
        @Test void TC16_ST_1() {
            CafeteriaService s = shop();
            assertEquals("Coffee 2.50 JOD (Available)", search(s, "Coffee"));
        }
        @Test void TC16_ST_2() {
            CafeteriaService s = shop();
            assertEquals("No matching items", search(s, "Pizza"));
        }
        @Test void TC16_ST_3() {
            CafeteriaService s = shop();
            assertEquals("Keyword must be 2–30 characters", search(s, "C"));
        }
        @Test void TC16_BR_1() {
            CafeteriaService s = shop();
            assertEquals("Coffee 2.50 JOD (Available)", search(s, "Coffee"));
        }
        @Test void TC16_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Keyword must be 2–30 characters", search(s, "C"));
        }
        @Test void TC16_BR_3() {
            CafeteriaService s = shop();
            assertEquals("Coffee 2.50 JOD (Available)", search(s, "Coffee"));
        }
        @Test void TC16_BR_4() {
            CafeteriaService s = shop();
            assertEquals("No matching items", search(s, "Pizza"));
        }
    }

    @Nested @DisplayName("R17 DeactivateItem")
    class R17_DeactivateItem {
        @Test void TC17_EP_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item deactivated", s.deactivateMenuItem(3, "Out of season"));
        }
        @Test void TC17_EP_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item not found", s.deactivateMenuItem(999, "Out of season"));
        }
        @Test void TC17_EP_3() {
            CafeteriaService s = shop(); admin(s); hidden(s);
            assertEquals("Item is already inactive", s.deactivateMenuItem(4, "Out of season"));
        }
        @Test void TC17_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Access is denied", s.deactivateMenuItem(3, "Out of season"));
        }
        @Test void TC17_BVA_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid reason", s.deactivateMenuItem(3, "A".repeat(4)));
        }
        @Test void TC17_BVA_2() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item deactivated", s.deactivateMenuItem(3, "A".repeat(5)));
        }
        @Test void TC17_BVA_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item deactivated", s.deactivateMenuItem(3, "A".repeat(100)));
        }
        @Test void TC17_BVA_4() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid reason", s.deactivateMenuItem(3, "A".repeat(101)));
        }
        @Test void TC17_ST_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item deactivated", s.deactivateMenuItem(3, "Out of season"));
        }
        @Test void TC17_ST_2() {
            CafeteriaService s = shop();
            assertEquals("Access is denied", s.deactivateMenuItem(3, "Out of season"));
        }
        @Test void TC17_ST_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item not found", s.deactivateMenuItem(999, "Out of season"));
        }
        @Test void TC17_ST_4() {
            CafeteriaService s = shop(); admin(s); hidden(s);
            assertEquals("Item is already inactive", s.deactivateMenuItem(4, "Out of season"));
        }
        @Test void TC17_ST_5() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid reason", s.deactivateMenuItem(3, "No"));
        }
        @Test void TC17_BR_1() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item deactivated", s.deactivateMenuItem(3, "Out of season"));
        }
        @Test void TC17_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Access is denied", s.deactivateMenuItem(3, "Out of season"));
        }
        @Test void TC17_BR_3() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Item not found", s.deactivateMenuItem(999, "Out of season"));
        }
        @Test void TC17_BR_4() {
            CafeteriaService s = shop(); admin(s); hidden(s);
            assertEquals("Item is already inactive", s.deactivateMenuItem(4, "Out of season"));
        }
        @Test void TC17_BR_5() {
            CafeteriaService s = shop(); admin(s);
            assertEquals("Invalid reason", s.deactivateMenuItem(3, "No"));
        }
    }

    @Nested @DisplayName("R18 DiscountCode")
    class R18_DiscountCode {
        @Test void TC18_EP_1() {
            CafeteriaService s = shop();
            assertEquals("Discount applied. Total: 7.20 JOD", s.applyDiscountCode("SAVE10", 8));
        }
        @Test void TC18_EP_2() {
            CafeteriaService s = shop();
            assertEquals("Invalid discount code", s.applyDiscountCode("ABC123", 8));
        }
        @Test void TC18_EP_3() {
            CafeteriaService s = shop();
            assertEquals("Code has expired", s.applyDiscountCode("OLD10", 8));
        }
        @Test void TC18_EP_4() {
            CafeteriaService s = shop();
            assertEquals("Discount code is required", s.applyDiscountCode("", 8));
        }
        @Test void TC18_BVA_1() {
            CafeteriaService s = shop();
            assertEquals("Subtotal not eligible", s.applyDiscountCode("SAVE10", 4.99));
        }
        @Test void TC18_BVA_2() {
            CafeteriaService s = shop();
            assertEquals("Discount applied. Total: 4.50 JOD", s.applyDiscountCode("SAVE10", 5.0));
        }
        @Test void TC18_BVA_3() {
            CafeteriaService s = shop();
            assertEquals("Discount applied. Total: 90.00 JOD", s.applyDiscountCode("SAVE10", 100.0));
        }
        @Test void TC18_BVA_4() {
            CafeteriaService s = shop();
            assertEquals("Subtotal not eligible", s.applyDiscountCode("SAVE10", 100.01));
        }
        @Test void TC18_ST_1() {
            CafeteriaService s = shop();
            assertEquals("Discount applied. Total: 7.20 JOD", s.applyDiscountCode("SAVE10", 8));
        }
        @Test void TC18_ST_2() {
            CafeteriaService s = shop();
            assertEquals("Discount code is required", s.applyDiscountCode("", 8));
        }
        @Test void TC18_ST_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid discount code", s.applyDiscountCode("ABC123", 8));
        }
        @Test void TC18_ST_4() {
            CafeteriaService s = shop();
            assertEquals("Code has expired", s.applyDiscountCode("OLD10", 8));
        }
        @Test void TC18_ST_5() {
            CafeteriaService s = shop();
            assertEquals("Subtotal not eligible", s.applyDiscountCode("SAVE10", 4.99));
        }
        @Test void TC18_BR_1() {
            CafeteriaService s = shop();
            assertEquals("Discount applied. Total: 7.20 JOD", s.applyDiscountCode("SAVE10", 8));
        }
        @Test void TC18_BR_2() {
            CafeteriaService s = shop();
            assertEquals("Discount code is required", s.applyDiscountCode("", 8));
        }
        @Test void TC18_BR_3() {
            CafeteriaService s = shop();
            assertEquals("Invalid discount code", s.applyDiscountCode("ABC123", 8));
        }
        @Test void TC18_BR_4() {
            CafeteriaService s = shop();
            assertEquals("Code has expired", s.applyDiscountCode("OLD10", 8));
        }
        @Test void TC18_BR_5() {
            CafeteriaService s = shop();
            assertEquals("Subtotal not eligible", s.applyDiscountCode("SAVE10", 4.99));
        }
    }

    @Nested @DisplayName("R19 ChangePassword")
    class R19_ChangePassword {
        @Test void TC19_EP_1() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password changed successfully", s.changePassword("Ghaida@123", "Ghaida@456", "Ghaida@456"));
        }
        @Test void TC19_EP_2() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Current password is incorrect", s.changePassword("Wrong@1", "Ghaida@456", "Ghaida@456"));
        }
        @Test void TC19_EP_3() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("New password must be different", s.changePassword("Ghaida@123", "Ghaida@123", "Ghaida@123"));
        }
        @Test void TC19_EP_4() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Passwords do not match", s.changePassword("Ghaida@123", "Ghaida@456", "Ghaida@999"));
        }
        @Test void TC19_BVA_1() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password too short", s.changePassword("Ghaida@123", "Gh@12", "Gh@12"));
        }
        @Test void TC19_BVA_2() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password changed successfully", s.changePassword("Ghaida@123", "Gh@123", "Gh@123"));
        }
        @Test void TC19_BVA_3() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password changed successfully", s.changePassword("Ghaida@123", "Ghaida@1234567890123", "Ghaida@1234567890123"));
        }
        @Test void TC19_BVA_4() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password too long", s.changePassword("Ghaida@123", "Ghaida@12345678901234", "Ghaida@12345678901234"));
        }
        @Test void TC19_ST_1() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password changed successfully", s.changePassword("Ghaida@123", "Ghaida@456", "Ghaida@456"));
        }
        @Test void TC19_ST_2() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Current password is incorrect", s.changePassword("Wrong@1", "Ghaida@456", "Ghaida@456"));
        }
        @Test void TC19_ST_3() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password too short", s.changePassword("Ghaida@123", "Gh@12", "Gh@12"));
        }
        @Test void TC19_ST_4() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("New password must be different", s.changePassword("Ghaida@123", "Ghaida@123", "Ghaida@123"));
        }
        @Test void TC19_ST_5() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Passwords do not match", s.changePassword("Ghaida@123", "Ghaida@456", "Ghaida@999"));
        }
        @Test void TC19_BR_1() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password changed successfully", s.changePassword("Ghaida@123", "Ghaida@456", "Ghaida@456"));
        }
        @Test void TC19_BR_2() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Current password is incorrect", s.changePassword("Wrong@1", "Ghaida@456", "Ghaida@456"));
        }
        @Test void TC19_BR_3() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Password too short", s.changePassword("Ghaida@123", "Gh@12", "Gh@12"));
        }
        @Test void TC19_BR_4() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("New password must be different", s.changePassword("Ghaida@123", "Ghaida@123", "Ghaida@123"));
        }
        @Test void TC19_BR_5() {
            CafeteriaService s = empty(); s.register("Ghaida", "ghaida@mail.com", "Ghaida@123");
            assertEquals("Passwords do not match", s.changePassword("Ghaida@123", "Ghaida@456", "Ghaida@999"));
        }
    }

    @Nested @DisplayName("R20 SalesReport")
    class R20_SalesReport {
        @Test void TC20_EP_1() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 3, Total sales: 15.00 JOD", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_EP_2() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 0, Total sales: 0.00 JOD", report(s, "2026-09-01", "2026-09-01"));
        }
        @Test void TC20_EP_3() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Invalid period", report(s, "2026-10-10", "2026-10-05"));
        }
        @Test void TC20_EP_4() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day);
            assertEquals("Access is denied", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_BVA_1() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Invalid period", report(s, "2026-10-10", "2026-10-09"));
        }
        @Test void TC20_BVA_2() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 3, Total sales: 15.00 JOD", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_BVA_3() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 3, Total sales: 15.00 JOD", report(s, "2026-10-01", "2026-10-31"));
        }
        @Test void TC20_BVA_4() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Invalid period", report(s, "2026-10-01", "2026-11-01"));
        }
        @Test void TC20_ST_1() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 3, Total sales: 15.00 JOD", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_ST_2() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 0, Total sales: 0.00 JOD", report(s, "2026-09-01", "2026-09-01"));
        }
        @Test void TC20_ST_3() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Invalid period", report(s, "2026-10-10", "2026-10-09"));
        }
        @Test void TC20_ST_4() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day);
            assertEquals("Access is denied", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_BR_1() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 3, Total sales: 15.00 JOD", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_BR_2() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day);
            assertEquals("Access is denied", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_BR_3() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Invalid period", report(s, "2026-10-01", "2026-11-01"));
        }
        @Test void TC20_BR_4() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 3, Total sales: 15.00 JOD", report(s, "2026-10-10", "2026-10-10"));
        }
        @Test void TC20_BR_5() {
            CafeteriaService s = shop(); LocalDate day = LocalDate.of(2026, 10, 10); order(s, 601, "COMPLETED", 5.00, day); order(s, 602, "COMPLETED", 7.50, day); order(s, 603, "COMPLETED", 2.50, day); admin(s);
            assertEquals("Orders: 0, Total sales: 0.00 JOD", report(s, "2026-09-01", "2026-09-01"));
        }
    }

    // ---- fixtures ----
    static CafeteriaService shop() {
        CafeteriaService s = new CafeteriaService();
        s.login("sara@mail.com", "Pass@123");
        return s;
    }
    static CafeteriaService empty() { return new CafeteriaService(false); }
    static void admin(CafeteriaService s) { s.login("admin@mail.com", "Admin@123"); }
    static CafeteriaService.MenuItem item(CafeteriaService s, int id) {
        return s.allMenuItems().stream().filter(m -> m.id == id).findFirst().orElseThrow();
    }
    static void hidden(CafeteriaService s) { s.restoreMenuItem(4, "Hidden Special", 3.00, 5, false); }
    static void order(CafeteriaService s, int id, String status, double total, LocalDate date) {
        s.restoreOrder(id, "sara@mail.com", Map.of(1, 1), total, status, null, 0, date, Instant.now());
    }
    static CafeteriaService withItems(int count) {
        CafeteriaService s = shop();
        for (int id = 1; id <= count; id++) s.restoreMenuItem(id, "Item " + id, 0.90, 5, true);
        return s;
    }
    static void fill(CafeteriaService s, int lines) {
        for (int id = 1; id <= lines; id++) s.addToCart(id, 1);
    }
    static String only(CafeteriaService s, String name) {
        return s.describeMenu(s.listMenu(50).stream().filter(m -> m.name.equals(name)).collect(Collectors.toList()));
    }
    static String search(CafeteriaService s, String keyword) {
        try {
            List<CafeteriaService.MenuItem> found = s.searchMenuItems(keyword);
            return found.isEmpty() ? "No matching items" : s.describeMenu(found);
        } catch (IllegalArgumentException e) { return e.getMessage(); }
    }
    static String report(CafeteriaService s, String from, String to) {
        return error(() -> s.viewSalesReport(LocalDate.parse(from), LocalDate.parse(to)));
    }
    /** Returns the rejection message, or the result as text when the call succeeds. */
    static String error(java.util.function.Supplier<Object> call) {
        try { return String.valueOf(call.get()); }
        catch (IllegalArgumentException | SecurityException e) { return e.getMessage(); }
    }
    static String ids(List<CafeteriaService.Order> orders) {
        return orders.stream().map(o -> String.valueOf(o.id)).collect(Collectors.joining(", "));
    }
    static String money(double value) { return String.format(Locale.US, "%.2f", value); }
}
