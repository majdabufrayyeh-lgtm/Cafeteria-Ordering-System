import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CafeteriaServiceTest {
    @Test void r1_registration_validatesAndCreatesCustomer(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Name is required",s.register(" ","x@mail.com","Pass123"));
        assertEquals("Password too short",s.register("X","x@mail.com","12345"));
        assertEquals("Password too long",s.register("X","x@mail.com","123456789012345678901"));
        assertEquals("Registration successful",s.register("Sara2","sara2@mail.com","Pass123"));
        assertEquals("Email already registered",s.register("Sara2","sara2@mail.com","Pass123"));
    }
    @Test void r2_loginAcceptsValidAndRejectsInvalid(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Login successful",s.login("sara@mail.com","Pass@123"));
        assertEquals("Email and password are required",s.login("","x"));
        assertEquals("Invalid email or password",s.login("sara@mail.com","wrong"));
    }
    @Test void r3_menuPagingAndInactiveFiltering(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals(3,s.listMenu(3).size());
        assertTrue(s.listMenu(3).stream().allMatch(x->x.active));
        assertThrows(IllegalArgumentException.class,()->s.listMenu(0));
        assertThrows(IllegalArgumentException.class,()->s.listMenu(51));
    }
    @Test void r4_addCartValidatesAvailabilityAndQuantity(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Item added to cart",s.addToCart(1,2));
        assertEquals(2,s.getCart().get(1));
        assertEquals("Item is unavailable",s.addToCart(3,1));
        assertEquals("Quantity must be 1–20",s.addToCart(1,0));
        s.allMenuItems().stream().filter(x->x.id==1).findFirst().orElseThrow().stock=1;
        assertEquals("Insufficient stock",s.addToCart(1,2));
    }
    @Test void r5_updateCartQuantity(){
        CafeteriaService s=RequirementsTest.shop();s.addToCart(1,2);
        assertEquals("Cart quantity updated",s.updateCartQuantity(1,5));
        assertEquals(5,s.getCart().get(1));
        assertEquals("Quantity must be 1–20",s.updateCartQuantity(1,21));
        assertEquals("Cart item not found",s.updateCartQuantity(99,1));
    }
    @Test void r6_removeCartLine(){
        CafeteriaService s=RequirementsTest.shop();s.addToCart(1,2);
        assertEquals("Item removed from cart",s.removeFromCart(1));
        assertTrue(s.getCart().isEmpty());
        assertEquals("Cart is empty",s.removeFromCart(1));
    }
    @Test void r7_checkoutCreatesOrderAndClearsCart(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Cart is empty",s.placeOrder("Pickup"));
        s.addToCart(1,2);
        String result=s.placeOrder("Pickup");
        assertTrue(result.startsWith("Order placed successfully"));assertTrue(s.getCart().isEmpty());
        assertEquals(2,s.viewOrderHistory(20).get(0).items.get(1));
        assertEquals("Unsupported order type",s.placeOrder("Delivery"));
    }
    @Test void r8_cancelOrderChecksStateAndWindow(){
        CafeteriaService s=RequirementsTest.shop();s.setOrderAgeMinutesForTest(501,6);
        assertEquals("Cancellation window expired",s.cancelOrder(501));
        s.setOrderAgeMinutesForTest(501,2);assertEquals("Order cancelled successfully",s.cancelOrder(501));
        assertEquals("Order cannot be cancelled",s.cancelOrder(501));
    }
    @Test void r9_discountThresholdAndInvalidValues(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Discount: 0.00, Total: 19.99 JOD",s.calculateTotalWithDiscount(19.99));
        assertEquals("Discount: 2.00, Total: 18.00 JOD",s.calculateTotalWithDiscount(20));
        assertEquals("Invalid subtotal amount",s.calculateTotalWithDiscount(0));
    }
    @Test void r10_paymentChecksAndUpdatesOrder(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Insufficient payment amount",s.processPayment(501,14.99));
        assertEquals("Payment successful, Change: 0.00",s.processPayment(501,15));
        assertEquals("Order is already paid",s.processPayment(501,20));
    }
    @Test void r11_historyIsPrivateAndNewestFirst(){
        CafeteriaService s=RequirementsTest.shop();s.addToCart(1,1);s.placeOrder("Pickup");
        assertTrue(s.viewOrderHistory(20).get(0).id>s.viewOrderHistory(20).get(1).id);
        assertThrows(IllegalArgumentException.class,()->s.viewOrderHistory(0));
    }
    @Test void r12_staffCanAdvanceOrderStatus(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Access denied",s.updateOrderStatus(501,"PREPARING",10));
        s.login("admin@mail.com","Admin@123");
        assertEquals("Invalid preparation time",s.updateOrderStatus(501,"PREPARING",0));
        assertEquals("Order status updated",s.updateOrderStatus(501,"PREPARING",10));
        assertEquals("Order status updated",s.updateOrderStatus(501,"READY",0));
        assertEquals("Invalid status transition",s.updateOrderStatus(501,"PENDING",0));
    }
    @Test void r13_adminAddsMenuItemWithPriceBounds(){
        CafeteriaService s=RequirementsTest.shop();s.login("admin@mail.com","Admin@123");
        assertEquals("Item added",s.addMenuItem("Falafel Wrap",.25));
        assertEquals("Item already exists",s.addMenuItem("Falafel Wrap",1));
        assertEquals("Invalid price",s.addMenuItem("Tea",50.01));
    }
    @Test void r14_adminUpdatesStockAndSoldOutState(){
        CafeteriaService s=RequirementsTest.shop();s.login("admin@mail.com","Admin@123");
        assertEquals("Stock updated; item is sold out",s.updateItemStock(2,0));
        assertFalse(s.allMenuItems().stream().filter(x->x.id==2).findFirst().orElseThrow().isAvailable());
        assertEquals("Invalid stock quantity",s.updateItemStock(2,501));
    }
    @Test void r15_customerRatesCompletedOrderOnce(){
        CafeteriaService s=RequirementsTest.shop();s.login("admin@mail.com","Admin@123");
        s.updateOrderStatus(501,"PREPARING",10);s.updateOrderStatus(501,"READY",0);s.updateOrderStatus(501,"COMPLETED",0);
        s.login("sara@mail.com","Pass@123");
        assertEquals("Thank you for your rating",s.rateCompletedOrder(501,5));
        assertEquals("Order already rated",s.rateCompletedOrder(501,4));
    }
    @Test void r16_searchValidatesKeywordAndFindsActiveItems(){
        CafeteriaService s=RequirementsTest.shop();assertEquals(1,s.searchMenuItems("Cof").size());
        assertTrue(s.searchMenuItems("zz").isEmpty());
        assertThrows(IllegalArgumentException.class,()->s.searchMenuItems("x"));
    }
    @Test void r17_adminDeactivatesItemWithReason(){
        CafeteriaService s=RequirementsTest.shop();s.login("admin@mail.com","Admin@123");
        assertEquals("Invalid reason",s.deactivateMenuItem(2,"No"));
        assertEquals("Item deactivated",s.deactivateMenuItem(2,"Out of season"));
        assertEquals("Item is already inactive",s.deactivateMenuItem(2,"Out of season"));
        assertFalse(s.listMenu(50).stream().anyMatch(x->x.id==2));
    }
    @Test void r18_discountCodeValidatesAndApplies(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Discount code is required",s.applyDiscountCode("",8));
        assertEquals("Invalid discount code",s.applyDiscountCode("ABC123",8));
        assertEquals("Subtotal not eligible",s.applyDiscountCode("SAVE10",4.99));
        assertEquals("Discount applied. Total: 7.20 JOD",s.applyDiscountCode("SAVE10",8));
    }
    @Test void r19_changePasswordValidatesAllFields(){
        CafeteriaService s=RequirementsTest.shop();
        assertEquals("Current password is incorrect",s.changePassword("bad","NewPass1","NewPass1"));
        assertEquals("Password too short",s.changePassword("Pass@123","abc","abc"));
        assertEquals("New password must be different",s.changePassword("Pass@123","Pass@123","Pass@123"));
        assertEquals("Passwords do not match",s.changePassword("Pass@123","NewPass1","NewPass2"));
        assertEquals("Password changed successfully",s.changePassword("Pass@123","NewPass1","NewPass1"));
    }
    @Test void r20_adminViewsSalesReportForValidPeriod(){
        CafeteriaService s=RequirementsTest.shop();s.login("admin@mail.com","Admin@123");
        s.updateOrderStatus(501,"PREPARING",10);s.updateOrderStatus(501,"READY",0);s.updateOrderStatus(501,"COMPLETED",0);
        assertEquals(1,s.viewSalesReport(LocalDate.now(),LocalDate.now()).orderCount);
        assertThrows(IllegalArgumentException.class,()->s.viewSalesReport(LocalDate.now(),LocalDate.now().minusDays(1)));
        s.login("sara@mail.com","Pass@123");assertThrows(SecurityException.class,()->s.viewSalesReport(LocalDate.now(),LocalDate.now()));
    }
}
