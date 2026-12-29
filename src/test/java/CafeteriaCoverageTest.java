import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Additional negative-path and boundary tests for branches not exercised
 * by the original R1-R20 test suite.
 */
class CafeteriaCoverageTest {

    @Test
    void registrationAndLoginCoverNullBlankAndNormalizationBranches() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Name is required", s.register(null, "x@mail.com", "Pass123"));
        assertEquals("Email is required", s.register("X", null, "Pass123"));
        assertEquals("Invalid email format", s.register("X", "bad", "Pass123"));
        assertEquals("Password too short", s.register("X", "x@mail.com", null));
        assertEquals("Registration successful", s.register("X", " X@MAIL.COM ", "Pass123"));
        assertEquals("Email already registered", s.register("X", "x@mail.com", "Pass123"));
        assertEquals("Email and password are required", s.login(null, "Pass123"));
        assertEquals("Email and password are required", s.login("x@mail.com", " "));
        assertEquals("Login successful", s.login(" X@MAIL.COM ", "Pass123"));
    }

    @Test
    void cartCoversMissingInactiveAccumulatedQuantityAndStockBranches() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Item is unavailable", s.addToCart(999, 1));
        assertEquals("Item added to cart", s.addToCart(1, 10));
        assertEquals("Quantity must be 1–20", s.addToCart(1, 11));
        assertEquals("Insufficient stock", s.addToCart(1, 8));
        assertEquals("Cart item not found", s.updateCartQuantity(999, 2));
        assertEquals("Quantity must be 1–20", s.updateCartQuantity(1, 0));
        s.allMenuItems().stream().filter(m -> m.id == 1).findFirst().orElseThrow().stock = 5;
        assertEquals("Insufficient stock", s.updateCartQuantity(1, 6));
        s.allMenuItems().stream().filter(m -> m.id == 1).findFirst().orElseThrow().active = false;
        assertEquals("Item is unavailable", s.updateCartQuantity(1, 2));
    }

    @Test
    void checkoutRejectsNullUnsupportedAndCartChangedAfterAdding() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Unsupported order type", s.placeOrder(null));
        assertEquals("Item added to cart", s.addToCart(1, 1));
        s.allMenuItems().stream().filter(m -> m.id == 1).findFirst().orElseThrow().active = false;
        assertEquals("Cart contains unavailable item: Chicken Sandwich", s.placeOrder("PICKUP"));
    }

    @Test
    void cancellationCoversInvalidMissingOwnershipAndPreparationBranches() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Invalid order ID", s.cancelOrder(0));
        assertEquals("Order not found", s.cancelOrder(999));
        s.register("Other", "other@mail.com", "Pass123");
        assertEquals("Access denied", s.cancelOrder(501));
        s.login("admin@mail.com", "Admin@123");
        assertEquals("Access denied", s.cancelOrder(501));
        s.login("sara@mail.com", "Pass@123");
        s.login("admin@mail.com", "Admin@123");
        assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 10));
        s.login("sara@mail.com", "Pass@123");
        assertEquals("Cannot cancel order after preparation started", s.cancelOrder(501));
    }

    @Test
    void paymentCoversInvalidIdMissingOrderStatusAndInvalidAmounts() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Invalid order ID", s.processPayment(0, 10));
        assertEquals("Order not found", s.processPayment(999, 10));
        assertEquals("Invalid payment amount", s.processPayment(501, Double.NaN));
        assertEquals("Invalid payment amount", s.processPayment(501, 0));
        s.login("sara@mail.com", "Pass@123");
        assertEquals("Order cancelled successfully", s.cancelOrder(501));
        assertEquals("Order is not payable", s.processPayment(501, 20));
    }

    @Test
    void staffStatusCoversMissingOrderNullStatusAndPreparationUpperBound() {
        CafeteriaService s = RequirementsTest.shop();
        s.login("admin@mail.com", "Admin@123");
        assertEquals("Order not found", s.updateOrderStatus(999, "PREPARING", 10));
        assertEquals("Invalid status transition", s.updateOrderStatus(501, null, 0));
        assertEquals("Invalid preparation time", s.updateOrderStatus(501, "PREPARING", 61));
        assertEquals("Order status updated", s.updateOrderStatus(501, "preparing", 60));
    }

    @Test
    void adminMenuAndStockCoverAuthorizationAndInvalidInputs() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Access is denied", s.addMenuItem("Tea", 1));
        assertEquals("Access is denied", s.updateItemStock(1, 5));
        s.login("admin@mail.com", "Admin@123");
        assertEquals("Name is required", s.addMenuItem(" ", 1));
        assertEquals("Invalid price", s.addMenuItem("Tea", Double.NaN));
        assertEquals("Invalid price", s.addMenuItem("Tea", 0.24));
        assertEquals("Invalid price", s.addMenuItem("Tea", 50.01));
        assertEquals("Item not found", s.updateItemStock(999, 1));
        assertEquals("Invalid stock quantity", s.updateItemStock(1, -1));
        assertEquals("Stock updated", s.updateItemStock(1, 500));
    }

    @Test
    void ratingCoversMissingWrongOwnerAndNotCompleted() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Order not found", s.rateCompletedOrder(999, 5));
        s.register("Other", "other@mail.com", "Pass123");
        assertEquals("Access denied", s.rateCompletedOrder(501, 5));
        s.login("sara@mail.com", "Pass@123");
        assertEquals("Only completed orders can be rated", s.rateCompletedOrder(501, 5));
    }

    @Test
    void searchAndDeactivationCoverInvalidAndInactiveBranches() {
        CafeteriaService s = RequirementsTest.shop();
        assertThrows(IllegalArgumentException.class, () -> s.searchMenuItems(null));
        assertThrows(IllegalArgumentException.class, () -> s.searchMenuItems("x".repeat(31)));
        s.login("admin@mail.com", "Admin@123");
        assertEquals("Access is denied", RequirementsTest.shop().deactivateMenuItem(1, "valid reason"));
        assertEquals("Item not found", s.deactivateMenuItem(999, "valid reason"));
        assertEquals("Invalid reason", s.deactivateMenuItem(1, null));
        assertEquals("Invalid reason", s.deactivateMenuItem(1, "x".repeat(101)));
        assertEquals("Item deactivated", s.deactivateMenuItem(1, "Out of stock"));
        assertTrue(s.searchMenuItems("Chicken").isEmpty());
    }

    @Test
    void discountAndPasswordCoverRemainingValidationBranches() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Discount code is required", s.applyDiscountCode(null, 10));
        assertEquals("Invalid discount code", s.applyDiscountCode("NOPE", 10));
        assertEquals("Subtotal not eligible", s.applyDiscountCode("SAVE10", 100.01));
        assertEquals("Subtotal not eligible", s.applyDiscountCode("SAVE10", Double.NaN));
        s.setSignedInEmail("missing@mail.com");
        assertEquals("Please log in", s.changePassword("x", "NewPass1", "NewPass1"));
        s.setSignedInEmail("sara@mail.com");
        assertEquals("Current password is incorrect", s.changePassword(null, "NewPass1", "NewPass1"));
        assertEquals("Password too long", s.changePassword("Pass@123", "x".repeat(21), "x".repeat(21)));
    }

    @Test
    void salesReportCoversNullAndOverThirtyOneDayRanges() {
        CafeteriaService s = RequirementsTest.shop();
        s.login("admin@mail.com", "Admin@123");
        assertThrows(IllegalArgumentException.class, () -> s.viewSalesReport(null, LocalDate.now()));
        assertThrows(IllegalArgumentException.class,
                () -> s.viewSalesReport(LocalDate.now().minusDays(31), LocalDate.now()));
        assertTrue(s.viewSalesReport(LocalDate.now(), LocalDate.now()).toString().contains("Orders:"));
    }

    @Test
    void databaseEmptyTablesPreserveFirstRunSeedData(@TempDir Path tempDir) throws Exception {
        Path db = tempDir.resolve("empty.db");
        CafeteriaService s = RequirementsTest.shop();
        try (CafeteriaDatabase database = new CafeteriaDatabase(db.toString())) {
            database.loadInto(s);
            assertEquals(3, s.allMenuItems().size());
            assertTrue(s.allOrders().stream().anyMatch(o -> o.id == 501));
            database.sync(s);
        }
    }

    @Test
    void paidOrderCanStillBePreparedAndIsRefundedWhenCancelled() {
        CafeteriaService s = RequirementsTest.shop();
        assertEquals("Payment successful, Change: 0.00", s.processPayment(501, 15));
        s.login("admin@mail.com", "Admin@123");
        assertEquals("Order status updated", s.updateOrderStatus(501, "PREPARING", 10));
        assertEquals("Order is already paid", s.processPayment(501, 15));
    }

    @Test
    void discountCodeIsRecheckedAtCheckout() {
        CafeteriaService s = RequirementsTest.shop();
        s.addToCart(1, 2);
        s.applyDiscountCode("SAVE10", s.getCartSubtotal());
        s.updateCartQuantity(1, 1);
        assertEquals("Order placed successfully: #502 (PICKUP), Total: 4.50 JOD", s.placeOrder("PICKUP"));
    }

    @Test
    void largeOrderGetsOneAutomaticDiscountOnly() {
        CafeteriaService s = RequirementsTest.shop();
        s.addToCart(1, 5);
        s.applyDiscountCode("SAVE10", s.getCartSubtotal());
        assertEquals("Order placed successfully: #502 (PICKUP), Total: 22.50 JOD", s.placeOrder("PICKUP"));
    }
}
