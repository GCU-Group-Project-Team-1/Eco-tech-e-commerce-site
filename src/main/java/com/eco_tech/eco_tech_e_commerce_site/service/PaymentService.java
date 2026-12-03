package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

// everything the orders table needs (the Stripe calls themselves are in StripeCheckoutController)
@Service
public class PaymentService {

    // same fees the checkout page already shows
    public static final BigDecimal BUYER_PROTECTION = new BigDecimal("4.95");
    public static final BigDecimal DELIVERY = new BigDecimal("3.50");

    // what the controller needs to know about an order
    public record Order(int id, String ref, int listingId, int buyerId, BigDecimal total,
                        String status, String firstName, String email) {
        // same style as the old order number: EC-00007
        public String displayRef() {
            return "EC-" + String.format("%05d", id);
        }
    }

    // saves the delivery details and returns the order's reference (a random id Stripe also gets)
    public String createPendingOrder(Integer listingId, Integer buyerId, BigDecimal total,
                                     String firstName, String lastName, String address,
                                     String town, String postcode, String email) {
        String ref = UUID.randomUUID().toString();
        Sql.run(() -> DBManager.executeUpdate(
                "INSERT INTO orders (order_ref, listing_id, buyer_id, total, status, "
                        + "first_name, last_name, address, town, postcode, email) "
                        + "VALUES (?, ?, ?, ?, 'pending', ?, ?, ?, ?, ?, ?)",
                ref, listingId, buyerId, total,
                firstName.trim(), lastName.trim(), address.trim(), town.trim(), postcode.trim(), email.trim()));
        return ref;
    }

    public void attachStripeSession(String ref, String sessionId) {
        Sql.run(() -> DBManager.executeUpdate(
                "UPDATE orders SET stripe_session_id = ? WHERE order_ref = ?", sessionId, ref));
    }

    // true if a different buyer started paying for this phone in the last ~30 minutes
    // (a Stripe page lasts 30 minutes, so that is how long the phone is "held")
    public boolean isHeldByAnotherBuyer(Integer listingId, Integer buyerId) {
        List<Map<String, Object>> rows = Sql.run(() -> DBManager.query(
                "SELECT COUNT(*) AS n FROM orders WHERE listing_id = ? AND buyer_id <> ? "
                        + "AND status = 'pending' AND created_at > (NOW() - INTERVAL 31 MINUTE)",
                listingId, buyerId));
        return !rows.isEmpty() && Sql.toInt(rows.get(0).get("n")) > 0;
    }

    // an order still waiting to hear back from Stripe.
    // stripeSessionId is null if creating the Stripe page failed, so it can't have been paid.
    public record PendingOrder(String ref, String stripeSessionId) {}

    // every order for this phone that is still pending, whoever the buyer is
    public List<PendingOrder> pendingOrdersFor(Integer listingId) {
        List<Map<String, Object>> rows = Sql.run(() -> DBManager.query(
                "SELECT order_ref, stripe_session_id FROM orders WHERE listing_id = ? AND status = 'pending'",
                listingId));
        List<PendingOrder> orders = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            orders.add(new PendingOrder((String) r.get("order_ref"), (String) r.get("stripe_session_id")));
        }
        return orders;
    }

    public Optional<Order> findByRef(String ref) {
        if (ref == null || ref.isBlank()) return Optional.empty();
        List<Map<String, Object>> rows = Sql.run(() -> DBManager.query(
                "SELECT order_id, order_ref, listing_id, buyer_id, total, status, first_name, email "
                        + "FROM orders WHERE order_ref = ?", ref));
        if (rows.isEmpty()) return Optional.empty();
        Map<String, Object> r = rows.get(0);
        return Optional.of(new Order(
                Sql.toInt(r.get("order_id")),
                (String) r.get("order_ref"),
                Sql.toInt(r.get("listing_id")),
                Sql.toInt(r.get("buyer_id")),
                Sql.toDecimal(r.get("total")),
                r.get("status").toString(),
                (String) r.get("first_name"),
                (String) r.get("email")));
    }

    // Called when Stripe says the money arrived. Safe to call more than once
    // (the success page AND the webhook both call it): only the first call does anything.
    public void markPaid(String ref) {
        int changed = Sql.run(() -> DBManager.executeUpdate(
                "UPDATE orders SET status = 'paid', paid_at = NOW() WHERE order_ref = ? AND status = 'pending'",
                ref));
        if (changed == 0) return;   // already handled

        Optional<Order> order = findByRef(ref);
        if (order.isEmpty()) return;

        // only an active phone can be sold, so a phone already sold can't be sold again
        int sold = Sql.run(() -> DBManager.executeUpdate(
                "UPDATE phone_listing SET status = 'sold' WHERE listing_id = ? AND status = 'active'",
                order.get().listingId()));
        if (sold == 0) {
            // paid, but the phone was no longer for sale: needs a manual refund
            Sql.run(() -> DBManager.executeUpdate(
                    "UPDATE orders SET status = 'needs_refund' WHERE order_ref = ?", ref));
        }
    }

    // buyer backed out, or the Stripe page expired. Does nothing to orders that are already paid.
    public void markCancelled(String ref) {
        Sql.run(() -> DBManager.executeUpdate(
                "UPDATE orders SET status = 'cancelled' WHERE order_ref = ? AND status = 'pending'", ref));
    }
}
