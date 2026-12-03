package com.eco_tech.eco_tech_e_commerce_site.service;
//unit test for PaymentService.java covering different tests compared to stripeCheckoutControllerTest.java, which is a controller test.
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PaymentServiceTest {

    private final PaymentService paymentService = new PaymentService();

    // Test buyer protection fee
    @Test
    void buyerProtectionFeeIsCorrect() {
        System.out.println("\nTEST: Buyer Protection Fee");
        System.out.println("Description: Verifies that the buyer protection fee is configured correctly.");
        System.out.println("Expected: £4.95");

        assertEquals(new BigDecimal("4.95"), PaymentService.BUYER_PROTECTION);

        System.out.println("Result: PASS - Buyer protection fee is £4.95.");
    }

    // Test delivery fee
    @Test
    void deliveryFeeIsCorrect() {
        System.out.println("\nTEST: Delivery Fee");
        System.out.println("Description: Verifies that the delivery fee is configured correctly.");
        System.out.println("Expected: £3.50");

        assertEquals(new BigDecimal("3.50"), PaymentService.DELIVERY);

        System.out.println("Result: PASS - Delivery fee is £3.50.");
    }

    // Test order reference formatting
    @Test
    void orderDisplaysReferenceCorrectly() {
        System.out.println("\nTEST: Order Reference Formatting");
        System.out.println("Description: Checks whether an order ID is formatted into a customer-facing reference.");
        System.out.println("Expected: Order ID 7 produces EC-00007.");

        PaymentService.Order order = new PaymentService.Order(
                7, "test-ref", 5, 2,
                new BigDecimal("337.45"),
                "pending", "Sam", "sam@example.com"
        );

        assertEquals("EC-00007", order.displayRef());

        System.out.println("Result: PASS - Order reference formatted correctly.");
    }

    // Test order reference zero-padding
    @Test
    void orderReferencePadsWithZeros() {
        System.out.println("\nTEST: Order Reference Zero-Padding");
        System.out.println("Description: Checks whether smaller order IDs are padded with leading zeros.");
        System.out.println("Expected: Order ID 1 produces EC-00001.");

        PaymentService.Order order = new PaymentService.Order(
                1, "test-ref", 5, 2,
                new BigDecimal("100.00"),
                "pending", "Sam", "sam@example.com"
        );

        assertEquals("EC-00001", order.displayRef());

        System.out.println("Result: PASS - Leading zeros were applied correctly.");
    }

    // Null references should return an empty Optional
    @Test
    void findByRefReturnsEmptyForNullReference() {
        System.out.println("\nTEST: Null Order Reference");
        System.out.println("Description: Checks how the service handles a null order reference.");
        System.out.println("Expected: An empty Optional is returned.");

        assertTrue(paymentService.findByRef(null).isEmpty());

        System.out.println("Result: PASS - Null reference handled correctly.");
    }

    // Blank references should return an empty Optional
    @Test
    void findByRefReturnsEmptyForBlankReference() {
        System.out.println("\nTEST: Blank Order Reference");
        System.out.println("Description: Checks how the service handles a blank or whitespace-only reference.");
        System.out.println("Expected: An empty Optional is returned.");

        assertTrue(paymentService.findByRef("   ").isEmpty());

        System.out.println("Result: PASS - Blank reference handled correctly.");
    }

    // bug log row 13: the controller asks Stripe about these before letting anyone else buy
    @Test
    void pendingOrdersForReturnsEveryPendingOrderForThatPhone() {
        Map<String, Object> sentToStripe = new HashMap<>();
        sentToStripe.put("order_ref", "ref-1");
        sentToStripe.put("stripe_session_id", "cs_test_1");
        Map<String, Object> neverReachedStripe = new HashMap<>();
        neverReachedStripe.put("order_ref", "ref-2");
        neverReachedStripe.put("stripe_session_id", null);

        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("query") ? List.of(sentToStripe, neverReachedStripe) : null);

        List<PaymentService.PendingOrder> orders;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            orders = paymentService.pendingOrdersFor(5);
        }

        assertEquals(List.of(new PaymentService.PendingOrder("ref-1", "cs_test_1"),
                new PaymentService.PendingOrder("ref-2", null)), orders);
        FakeDb.Call query = fake.calls("query").get(0);
        assertTrue(query.sql().contains("status = 'pending'"));
        assertTrue(query.sql().contains("listing_id = ?"));
        assertEquals(5, query.arg(1));
    }
}
