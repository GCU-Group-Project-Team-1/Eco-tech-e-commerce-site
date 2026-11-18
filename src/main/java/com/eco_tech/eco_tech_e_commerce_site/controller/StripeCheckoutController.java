package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.PaymentService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Optional;

/**
 * Pays for a phone through Stripe Checkout (Stripe's own hosted payment page).
 *
 *   POST /checkout/stripe   the checkout form lands here, then we send the buyer to Stripe
 *   GET  /checkout/success  Stripe sends the buyer back here after paying
 *   GET  /checkout/cancel   Stripe sends the buyer back here if they back out
 *   POST /stripe/webhook    Stripe tells our server the payment finished (backup for the success page)
 *
 * Card details only ever go to Stripe. We never see or store them.
 * The old POST /checkout in CheckoutController is left alone.
 */
@Controller
public class StripeCheckoutController {

    // the keys come from environment variables (see application.properties).
    // They default to empty so the site still starts without Stripe set up.
    @Value("${stripe.secret-key:}")
    private String secretKey;

    @Value("${stripe.webhook-secret:}")
    private String webhookSecret;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private final ListingService listingService;
    private final PaymentService paymentService;

    public StripeCheckoutController(ListingService listingService, PaymentService paymentService) {
        this.listingService = listingService;
        this.paymentService = paymentService;
    }

    // ---------- 1. checkout form -> Stripe ----------

    @PostMapping("/checkout/stripe")
    public String pay(@RequestParam Integer listingId,
                      @RequestParam String firstName,
                      @RequestParam String lastName,
                      @RequestParam String address,
                      @RequestParam String town,
                      @RequestParam String postcode,
                      @RequestParam String email,
                      HttpServletRequest request,
                      Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        // the page limits the boxes already, but anyone can skip that, so check here too.
        // Too long would crash on the database column, so send them back to the form with a message.
        String problem = checkDetails(firstName, lastName, address, town, postcode, email);
        if (problem != null) {
            return "redirect:/checkout?listing=" + listingId + "&problem=" + problem;
        }

        if (secretKey.isBlank()) {
            model.addAttribute("error", "Payments aren't set up on this computer yet (STRIPE_SECRET_KEY is missing).");
            return "checkout";
        }

        // never trust the browser: load the phone and its price from the database
        Listing listing;
        try {
            listing = listingService.getById(listingId);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "We couldn't find that phone.");
            return "checkout";
        }
        if (listing.getSeller().getId().equals(userId)) {
            model.addAttribute("error", "You can't buy your own listing.");
            return "checkout";
        }
        if (listing.getStatus() != Listing.Status.active) {
            model.addAttribute("error", "Sorry, that phone isn't available any more.");
            return "checkout";
        }
        if (paymentService.isHeldByAnotherBuyer(listingId, userId)) {
            model.addAttribute("error", "Someone else is paying for that phone right now. Try again in a few minutes.");
            return "checkout";
        }

        BigDecimal total = listing.getPrice()
                .add(PaymentService.BUYER_PROTECTION)
                .add(PaymentService.DELIVERY);
        String orderRef = paymentService.createPendingOrder(
                listingId, userId, total, firstName, lastName, address, town, postcode, email);

        try {
            Stripe.apiKey = secretKey;

            String phoneName = listing.getModel().getBrand() + " " + listing.getModel().getModelName()
                    + " - " + listing.getStorageGb() + "GB";

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setCustomerEmail(email.trim())
                    .setClientReferenceId(orderRef)
                    .putMetadata("orderRef", orderRef)
                    .setExpiresAt(Instant.now().plusSeconds(31 * 60).getEpochSecond())   // Stripe's minimum is 30 min
                    .setSuccessUrl(baseUrl + "/checkout/success?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(baseUrl + "/checkout/cancel?order=" + orderRef)
                    .addLineItem(lineItem(phoneName, listing.getPrice()))
                    .addLineItem(lineItem("Buyer protection", PaymentService.BUYER_PROTECTION))
                    .addLineItem(lineItem("Standard delivery", PaymentService.DELIVERY))
                    .build();

            Session session = Session.create(params);
            paymentService.attachStripeSession(orderRef, session.getId());
            return "redirect:" + session.getUrl();

        } catch (StripeException e) {
            paymentService.markCancelled(orderRef);
            model.addAttribute("error", "We couldn't reach the payment provider. Please try again.");
            return "checkout";
        }
    }

    // ---------- 2. back from Stripe after paying ----------

    @GetMapping("/checkout/success")
    public String success(@RequestParam("session_id") String sessionId,
                          HttpServletRequest request,
                          Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";
        if (secretKey.isBlank()) return "redirect:/listings";

        try {
            Stripe.apiKey = secretKey;
            // ask Stripe directly, so a made-up session_id in the address bar proves nothing
            Session session = Session.retrieve(sessionId);

            String orderRef = session.getMetadata() == null ? null : session.getMetadata().get("orderRef");
            Optional<PaymentService.Order> found = paymentService.findByRef(orderRef);
            if (found.isEmpty() || found.get().buyerId() != userId) {
                model.addAttribute("error", "We couldn't find that order.");
                return "checkout";
            }

            if (!"paid".equals(session.getPaymentStatus())) {
                model.addAttribute("error", "We haven't received your payment yet. Check your account in a minute.");
                return "checkout";
            }

            paymentService.markPaid(orderRef);   // does nothing if the webhook already did it
            PaymentService.Order order = paymentService.findByRef(orderRef).orElse(found.get());

            if ("needs_refund".equals(order.status())) {
                model.addAttribute("error", "Your payment went through, but that phone was sold to someone else first. "
                        + "We'll refund you. Quote order " + order.displayRef() + " if you contact us.");
                return "checkout";
            }

            // checkout-done.html already shows these
            model.addAttribute("listing", listingService.getById(order.listingId()));
            model.addAttribute("total", order.total());
            model.addAttribute("firstName", order.firstName());
            model.addAttribute("email", order.email());
            model.addAttribute("orderRef", order.displayRef());
            return "checkout-done";

        } catch (StripeException e) {
            model.addAttribute("error", "We couldn't check your payment with Stripe. Check your account in a minute.");
            return "checkout";
        }
    }

    // ---------- 3. buyer backed out on Stripe's page ----------

    @GetMapping("/checkout/cancel")
    public String cancel(@RequestParam("order") String orderRef, HttpServletRequest request) {
        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        Optional<PaymentService.Order> order = paymentService.findByRef(orderRef);
        if (order.isEmpty() || order.get().buyerId() != userId) return "redirect:/listings";

        paymentService.markCancelled(orderRef);
        return "redirect:/checkout?listing=" + order.get().listingId();   // back to the checkout page
    }

    // ---------- 4. Stripe -> our server ----------
    // Must read the raw body as a String, or the signature check fails.
    // Stripe isn't logged in, which is fine because the site has no login filter.

    @PostMapping("/stripe/webhook")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader(value = "Stripe-Signature", required = false) String signature) {

        if (webhookSecret.isBlank() || signature == null) {
            return ResponseEntity.status(503).body("Webhook not configured");
        }

        Event event;
        try {
            event = Webhook.constructEvent(payload, signature, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().body("Invalid signature");
        }

        String type = event.getType();
        if (!"checkout.session.completed".equals(type) && !"checkout.session.expired".equals(type)) {
            return ResponseEntity.ok("ignored");
        }

        StripeObject object = event.getDataObjectDeserializer().getObject().orElse(null);
        if (object == null) {
            try {
                object = event.getDataObjectDeserializer().deserializeUnsafe();   // Stripe API version mismatch
            } catch (Exception e) {
                return ResponseEntity.status(500).body("Could not read event");
            }
        }

        Session session = (Session) object;
        String orderRef = session.getMetadata() == null ? null : session.getMetadata().get("orderRef");
        if (orderRef == null) return ResponseEntity.ok("no order");

        if ("checkout.session.completed".equals(type) && "paid".equals(session.getPaymentStatus())) {
            paymentService.markPaid(orderRef);
        } else if ("checkout.session.expired".equals(type)) {
            paymentService.markCancelled(orderRef);
        }
        return ResponseEntity.ok("received");
    }

    // ---------- helpers ----------

    // these match the column sizes in the orders table (003_orders.sql) and the maxlength on checkout.html
    static final int MAX_NAME = 60;
    static final int MAX_ADDRESS = 255;
    static final int MAX_TOWN = 100;
    static final int MAX_POSTCODE = 20;
    static final int MAX_EMAIL = 255;

    // returns "missing" or "too-long", or null if everything is fine
    private static String checkDetails(String firstName, String lastName, String address,
                                       String town, String postcode, String email) {
        String[] values = {firstName, lastName, address, town, postcode, email};
        int[] limits = {MAX_NAME, MAX_NAME, MAX_ADDRESS, MAX_TOWN, MAX_POSTCODE, MAX_EMAIL};
        for (String v : values) {
            if (v == null || v.isBlank()) return "missing";
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i].trim().length() > limits[i]) return "too-long";
        }
        return null;
    }

    // Stripe wants whole pence, so £329.00 becomes 32900
    private static SessionCreateParams.LineItem lineItem(String name, BigDecimal pounds) {
        long pence = pounds.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        return SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency("gbp")
                        .setUnitAmount(pence)
                        .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                .setName(name)
                                .build())
                        .build())
                .build();
    }
}