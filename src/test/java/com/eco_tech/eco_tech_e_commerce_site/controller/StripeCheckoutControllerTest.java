package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.PaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// None of these reach Stripe: every case stops before the Stripe call, so no key or internet is needed.
class StripeCheckoutControllerTest {

    private ListingService listingService;
    private PaymentService paymentService;
    private StripeCheckoutController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        listingService = mock(ListingService.class);
        paymentService = mock(PaymentService.class);
        controller = new StripeCheckoutController(listingService, paymentService);
        // the real values come from application.properties, so set them by hand here
        ReflectionTestUtils.setField(controller, "secretKey", "sk_test_fake");
        ReflectionTestUtils.setField(controller, "webhookSecret", "whsec_fake");
        ReflectionTestUtils.setField(controller, "baseUrl", "http://localhost:8080");
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    private static Listing listing(int sellerId, Listing.Status status) {
        Listing listing = new Listing();
        listing.setId(5);
        listing.setPrice(new BigDecimal("329.00"));
        User seller = new User();
        seller.setId(sellerId);
        listing.setSeller(seller);
        listing.setStatus(status);
        return listing;
    }

    // a valid checkout form, with one box swapped out if you ask
    private static MockHttpServletRequestBuilder form(String boxName, String boxValue) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("listingId", "5");
        params.put("firstName", "Sam");
        params.put("lastName", "Lee");
        params.put("address", "1 High Street");
        params.put("town", "Glasgow");
        params.put("postcode", "G1 1AA");
        params.put("email", "sam@example.com");
        if (boxName != null) params.put(boxName, boxValue);

        MockHttpServletRequestBuilder request = post("/checkout/stripe");
        params.forEach((name, value) -> request.param(name, value));
        return request;
    }

    @Test
    void payingNeedsALogin() throws Exception {
        mockMvc.perform(form(null, null))
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(paymentService);
    }

    @Test
    void aTooLongAddressGoesBackToTheFormInsteadOfCrashing() throws Exception {
        mockMvc.perform(form("address", "a".repeat(256)).sessionAttr("userId", 9))
                .andExpect(redirectedUrl("/checkout?listing=5&problem=too-long"));

        verifyNoInteractions(paymentService);
    }

    @Test
    void aTooLongPostcodeGoesBackToTheForm() throws Exception {
        mockMvc.perform(form("postcode", "G".repeat(21)).sessionAttr("userId", 9))
                .andExpect(redirectedUrl("/checkout?listing=5&problem=too-long"));
    }

    @Test
    void aBlankBoxGoesBackToTheForm() throws Exception {
        mockMvc.perform(form("town", "   ").sessionAttr("userId", 9))
                .andExpect(redirectedUrl("/checkout?listing=5&problem=missing"));

        verifyNoInteractions(paymentService);
    }

    @Test
    void aBadEmailGoesBackToTheFormWithAMessageOnThatBox() throws Exception {
        mockMvc.perform(form("email", "sam@example").sessionAttr("userId", 9))
                .andExpect(redirectedUrl("/checkout?listing=5&problem=invalid"))
                .andExpect(flash().attribute("fieldErrors",
                        Map.of("email", "Enter an email address like name@example.com.")));

        verifyNoInteractions(paymentService);
    }

    @Test
    void aBadPostcodeGoesBackToTheForm() throws Exception {
        mockMvc.perform(form("postcode", "12345").sessionAttr("userId", 9))
                .andExpect(redirectedUrl("/checkout?listing=5&problem=invalid"))
                .andExpect(flash().attribute("fieldErrors",
                        Map.of("postcode", "Enter a UK postcode, like G1 1AA.")));

        verifyNoInteractions(paymentService);
    }

    @Test
    void whatWasTypedIsSentBackSoTheBuyerDoesntRetypeIt() throws Exception {
        mockMvc.perform(form("email", "nope").sessionAttr("userId", 9))
                .andExpect(flash().attribute("form", org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.hasEntry("firstName", "Sam"),
                        org.hamcrest.Matchers.hasEntry("email", "nope"))));
    }

    @Test
    void aBoxLeftOutOfTheFormCountsAsMissingInsteadOfAnErrorPage() throws Exception {
        mockMvc.perform(post("/checkout/stripe").sessionAttr("userId", 9).param("listingId", "5"))
                .andExpect(redirectedUrl("/checkout?listing=5&problem=missing"));
    }

    @Test
    void theOrderIsSavedWithTidiedUpDetails() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        // stop just after the order is saved, so Stripe is never called
        when(paymentService.createPendingOrder(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("stop here"));

        try {
            mockMvc.perform(post("/checkout/stripe").sessionAttr("userId", 9)
                    .param("listingId", "5").param("firstName", " Sam ").param("lastName", "Lee")
                    .param("address", "1 High Street").param("town", "Glasgow")
                    .param("postcode", " g1 1aa ").param("email", " sam@example.com "));
        } catch (Exception expected) {
            // the IllegalStateException above
        }

        verify(paymentService).createPendingOrder(eq(5), eq(9), any(), eq("Sam"), eq("Lee"), eq("1 High Street"),
                eq("Glasgow"), eq("G1 1AA"), eq("sam@example.com"));
    }

    @Test
    void youCantPayForYourOwnListing() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(9, Listing.Status.active));

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("error", "You can't buy your own listing."));
    }

    @Test
    void youCantPayForAPhoneThatIsAlreadySold() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.sold));

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(model().attribute("error", "Sorry, that phone isn't available any more."));
    }

    @Test
    void youCantPayWhileSomeoneElseIsPayingForTheSamePhone() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        when(paymentService.isHeldByAnotherBuyer(5, 9)).thenReturn(true);

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(model().attribute("error",
                        "Someone else is paying for that phone right now. Try again in a few minutes."));
    }

    @Test
    void withoutAStripeKeyYouGetAFriendlyMessage() throws Exception {
        ReflectionTestUtils.setField(controller, "secretKey", "");

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("error",
                        "Payments aren't set up on this computer yet (STRIPE_SECRET_KEY is missing)."));
    }

    // ---------- bug log row 13: same phone bought twice ----------

    // swaps in a controller whose Stripe lookups give the answer the test wants (no real Stripe call)
    private void fakeStripe(Session answer, StripeException failure) {
        controller = new StripeCheckoutController(listingService, paymentService) {
            @Override
            protected Session retrieveSession(String sessionId) throws StripeException {
                if (failure != null) throw failure;
                return answer;
            }
        };
        ReflectionTestUtils.setField(controller, "secretKey", "sk_test_fake");
        ReflectionTestUtils.setField(controller, "webhookSecret", "whsec_fake");
        ReflectionTestUtils.setField(controller, "baseUrl", "http://localhost:8080");
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    private static Session stripeSession(String paymentStatus, String status) {
        Session session = mock(Session.class);
        when(session.getPaymentStatus()).thenReturn(paymentStatus);
        when(session.getStatus()).thenReturn(status);
        return session;
    }

    @Test
    void aPaymentNobodyCameBackForIsRecordedBeforeSomeoneElseCanBuy() throws Exception {
        // an earlier buyer paid on Stripe and closed the tab, and there's no webhook
        fakeStripe(stripeSession("paid", "complete"), null);
        when(paymentService.pendingOrdersFor(5))
                .thenReturn(List.of(new PaymentService.PendingOrder("old-ref", "cs_test_old")));
        // once markPaid has run, the phone is sold
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.sold));

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(model().attribute("error", "Sorry, that phone isn't available any more."));

        verify(paymentService).markPaid("old-ref");
        verify(paymentService, never()).createPendingOrder(any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void anExpiredUnpaidOrderIsCancelled() throws Exception {
        fakeStripe(stripeSession("unpaid", "expired"), null);
        when(paymentService.pendingOrdersFor(5))
                .thenReturn(List.of(new PaymentService.PendingOrder("old-ref", "cs_test_old")));
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        // stop before the real Stripe call
        when(paymentService.isHeldByAnotherBuyer(5, 9)).thenReturn(true);

        mockMvc.perform(form(null, null).sessionAttr("userId", 9));

        verify(paymentService).markCancelled("old-ref");
        verify(paymentService, never()).markPaid(any());
    }

    @Test
    void anOrderThatNeverReachedStripeIsSkipped() throws Exception {
        fakeStripe(null, mock(StripeException.class));   // would fail if it asked Stripe
        when(paymentService.pendingOrdersFor(5))
                .thenReturn(List.of(new PaymentService.PendingOrder("old-ref", null)));
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        when(paymentService.isHeldByAnotherBuyer(5, 9)).thenReturn(true);

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(model().attribute("error",
                        "Someone else is paying for that phone right now. Try again in a few minutes."));
    }

    @Test
    void ifStripeCantBeCheckedNobodyElseCanBuy() throws Exception {
        fakeStripe(null, mock(StripeException.class));
        when(paymentService.pendingOrdersFor(5))
                .thenReturn(List.of(new PaymentService.PendingOrder("old-ref", "cs_test_old")));

        mockMvc.perform(form(null, null).sessionAttr("userId", 9))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("error",
                        "We couldn't check whether that phone is still available. Please try again in a minute."));

        verify(paymentService, never()).createPendingOrder(any(), any(), any(), any(), any(), any(), any(), any(), any());
    }
}
