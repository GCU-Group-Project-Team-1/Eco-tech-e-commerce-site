package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class CheckoutControllerTest {

    private ListingService listingService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        listingService = mock(ListingService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new CheckoutController(listingService))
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

    // ---------- the checkout page ----------

    @Test
    void checkoutNeedsALogin() throws Exception {
        mockMvc.perform(get("/checkout").param("listing", "5"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void checkoutAddsTheFeesToThePrice() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").sessionAttr("userId", 9))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("protection", new BigDecimal("4.95")))
                .andExpect(model().attribute("delivery", new BigDecimal("3.50")))
                .andExpect(model().attribute("total", new BigDecimal("337.45")))
                .andExpect(model().attributeDoesNotExist("error"));
    }

    @Test
    void youCantCheckOutYourOwnListing() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(9, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").sessionAttr("userId", 9))
                .andExpect(model().attribute("error", "You can't buy your own listing."));
    }

    @Test
    void youCantCheckOutAPhoneThatIsAlreadySold() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.sold));

        mockMvc.perform(get("/checkout").param("listing", "5").sessionAttr("userId", 9))
                .andExpect(model().attribute("error", "Sorry, that phone isn't available any more."));
    }

    @Test
    void anUnknownListingShowsAnError() throws Exception {
        when(listingService.getById(99)).thenThrow(new IllegalArgumentException("No listing"));

        mockMvc.perform(get("/checkout").param("listing", "99").sessionAttr("userId", 9))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("error", "We couldn't find that phone."));
    }

    // ---------- confirming the order ----------

    @Test
    void confirmingNeedsALogin() throws Exception {
        mockMvc.perform(post("/checkout")
                        .param("listingId", "5").param("firstName", "Sam").param("email", "sam@example.com"))
                .andExpect(redirectedUrl("/login"));

        verify(listingService, never()).buy(anyInt(), anyInt());
    }

    @Test
    void aSuccessfulOrderMarksThePhoneSoldAndShowsAReference() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        when(listingService.buy(5, 9)).thenReturn(true);

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "Sam").param("email", "sam@example.com")
                        .param("lastName", "Reid").param("address", "1 Main St").param("town", "Glasgow").param("postcode", "G4 0BA"))
                .andExpect(view().name("checkout-done"))
                .andExpect(model().attribute("orderRef", "EC-00005"))
                .andExpect(model().attribute("firstName", "Sam"))
                .andExpect(model().attribute("email", "sam@example.com"));

        verify(listingService).buy(5, 9);
    }

    @Test
    void ifSomeoneElseBoughtItFirstTheOrderFails() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        when(listingService.buy(5, 9)).thenReturn(false);

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "Sam").param("email", "sam@example.com")
                        .param("lastName", "Reid").param("address", "1 Main St").param("town", "Glasgow").param("postcode", "G4 0BA"))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("error", "Sorry, that phone isn't available any more."));
    }

    @Test
    void ordersForYourOwnListingNeverReachTheBuyStep() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(9, Listing.Status.active));

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "Sam").param("email", "sam@example.com"))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("error", "You can't buy your own listing."));

        verify(listingService, never()).buy(anyInt(), anyInt());
    }

    // ---------- checking what the buyer typed ----------

    @Test
    void everyBadDeliveryFieldGetsItsOwnMessage() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "   ").param("lastName", "Reid")
                        .param("address", "1 Main St").param("town", "Glasgow")
                        .param("postcode", "12345").param("email", "not-an-email"))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("fieldErrors", Map.of(
                        "firstName", "Enter your first name (60 characters max).",
                        "postcode", "Enter a UK postcode, e.g. G4 0BA.",
                        "email", "Enter a valid email address.")))
                .andExpect(model().attribute("form", org.hamcrest.Matchers.hasEntry("town", "Glasgow")))
                .andExpect(model().attributeDoesNotExist("error"));

        verify(listingService, never()).buy(anyInt(), anyInt());
    }

    @Test
    void missingDeliveryFieldsAreAllReported() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9).param("listingId", "5"))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("fieldErrors", org.hamcrest.Matchers.aMapWithSize(6)));

        verify(listingService, never()).buy(anyInt(), anyInt());
    }

    @Test
    void aFirstNameOver60CharactersIsRejected() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "x".repeat(61)).param("lastName", "Reid")
                        .param("address", "1 Main St").param("town", "Glasgow")
                        .param("postcode", "G4 0BA").param("email", "sam@example.com"))
                .andExpect(model().attribute("fieldErrors",
                        Map.of("firstName", "Enter your first name (60 characters max).")));

        verify(listingService, never()).buy(anyInt(), anyInt());
    }

    @Test
    void theNameAndEmailAreTrimmedOnTheConfirmationPage() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));
        when(listingService.buy(5, 9)).thenReturn(true);

        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "  Sam ").param("lastName", "Reid")
                        .param("address", "1 Main St").param("town", "Glasgow")
                        .param("postcode", "g40ba").param("email", " sam@example.com "))
                .andExpect(view().name("checkout-done"))
                .andExpect(model().attribute("firstName", "Sam"))
                .andExpect(model().attribute("email", "sam@example.com"));
    }
}
