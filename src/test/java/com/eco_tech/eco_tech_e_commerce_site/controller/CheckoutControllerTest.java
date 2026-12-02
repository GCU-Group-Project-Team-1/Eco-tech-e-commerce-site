package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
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

    @Test
    void aTooLongDetailShowsAMessageAndKeepsTheForm() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").param("problem", "too-long")
                        .sessionAttr("userId", 9))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("formError",
                        "One of your details is too long. Please shorten it and try again."))
                .andExpect(model().attributeDoesNotExist("error"));
    }

    @Test
    void aMissingDetailShowsAMessage() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").param("problem", "missing")
                        .sessionAttr("userId", 9))
                .andExpect(model().attribute("formError", "Please fill in every box."));
    }

    @Test
    void aDetailInTheWrongFormatShowsAMessage() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").param("problem", "invalid")
                        .sessionAttr("userId", 9))
                .andExpect(model().attribute("formError",
                        "Some of your details need fixing. Check the boxes marked below."));
    }

    @Test
    void theBoxMessagesAndTypedDetailsReachThePage() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").param("problem", "invalid")
                        .flashAttr("fieldErrors", java.util.Map.of("postcode", "Enter a UK postcode, like G1 1AA."))
                        .flashAttr("form", java.util.Map.of("postcode", "12345"))
                        .sessionAttr("userId", 9))
                .andExpect(model().attribute("fieldErrors",
                        java.util.Map.of("postcode", "Enter a UK postcode, like G1 1AA.")))
                .andExpect(model().attribute("form", java.util.Map.of("postcode", "12345")));
    }

    @Test
    void anUnknownProblemCodeShowsNoMessage() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/checkout").param("listing", "5").param("problem", "<b>hi</b>")
                        .sessionAttr("userId", 9))
                .andExpect(model().attributeDoesNotExist("formError"));
    }

    // ---------- paying ----------

    // buying without paying used to live here. Now only POST /checkout/stripe can start a purchase.
    @Test
    void thereIsNoWayToBuyWithoutPayingAnyMore() throws Exception {
        mockMvc.perform(post("/checkout").sessionAttr("userId", 9)
                        .param("listingId", "5").param("firstName", "Sam").param("email", "sam@example.com"))
                .andExpect(status().isMethodNotAllowed());
    }
}