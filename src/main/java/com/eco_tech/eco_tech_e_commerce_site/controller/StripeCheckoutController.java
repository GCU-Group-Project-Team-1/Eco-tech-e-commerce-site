package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.DeliveryDetails;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;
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
                      @RequestParam(required = false) String firstName,
                      @RequestParam(required = false) String lastName,
                      @RequestParam(required = false) String address,
                      @RequestParam(required = false) String town,
                      @RequestParam(required = false) String postcode,
                      @RequestParam(required = false) String email,
                      HttpServletRequest request,
                      Model model,
                      RedirectAttributes redirect) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        // the page checks the boxes already, but anyone can skip that, so check everything here too.
        // If anything is wrong, go back to the form with a message on each bad box and what they typed.
        DeliveryDetails details = DeliveryDetails.of(firstName, lastName, address, town, postcode, email);
        Map<String, String> fieldErrors = details.fieldErrors();
        if (!fieldErrors.isEmpty()) {
            redirect.addFlashAttribute("fieldErrors", fieldErrors);
            redirect.addFlashAttribute("form", details.asForm());
            return "redirect:/checkout?listing=" + listingId + "&problem=" + details.problemCode();
        }

        if (secretKey.isBlank()) {
            model.addAttribute("error", "Payments aren't set up on this computer yet (STRIPE_SECRET_KEY is missing).");
            return "checkout";
        }

        // before anyone else can buy, find out what happened to earlier unfinished payments for this phone
        if (!settlePendingOrders(listingId)) {
            model.addAttribute("error", "We couldn't check whether that phone is still available. Please try again in a minute.");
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
                listingId, userId, total, details.firstName(), details.lastName(), details.address(),
                details.town(), details.postcode(), details.email());

        try {
            Stripe.apiKey = secretKey;

            String phoneName = listing.getModel().getBrand() + " " + listing.getModel().getModelName()
                    + " - " + listing.getStorageGb() + "GB";

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setCustomerEmail(details.email())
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

    // Asks Stripe about every order for this phone that is still "pending" (bug log row 13).
    // Without the webhook, a buyer who pays and then closes the tab never comes back to the
    // success page, so their order stays pending and the phone goes back on sale once the
    // 31-minute hold runs out. Someone else could then pay for the same phone.
    // Checking with Stripe here records that payment first, so the phone shows as sold.
    // Returns false if Stripe can't be reached, so we never risk selling a phone twice.
    private boolean settlePendingOrders(Integer listingId) {
        for (PaymentService.PendingOrder pending : paymentService.pendingOrdersFor(listingId)) {
            if (pending.stripeSessionId() == null) continue;   // never reached Stripe, so not paid
            try {
                Session session = retrieveSession(pending.stripeSessionId());
                if ("paid".equals(session.getPaymentStatus())) {
                    paymentService.markPaid(pending.ref());        // marks the phone sold
                } else if ("expired".equals(session.getStatus())) {
                    paymentService.markCancelled(pending.ref());   // the buyer never paid
                }
                // otherwise the buyer is still on Stripe's page: the hold covers that
            } catch (StripeException e) {
                return false;
            }
        }
        return true;
    }

    // on its own so the tests can fake Stripe's answer instead of calling Stripe
    protected Session retrieveSession(String sessionId) throws StripeException {
        Stripe.apiKey = secretKey;
        return Session.retrieve(sessionId);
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
