package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// forms now report their own mistakes field by field, so this page is only for
// links that were typed or edited by hand
class BadInputHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ListingService listingService = mock(ListingService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ListingController(listingService), new CheckoutController(listingService))
                .setControllerAdvice(new BadInputHandler())
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    @Test
    void aListingIdThatIsNotANumberShowsTheFriendlyPage() throws Exception {
        mockMvc.perform(get("/listings/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("bad-request"));
    }

    @Test
    void aCheckoutLinkWithABadListingShowsTheFriendlyPage() throws Exception {
        mockMvc.perform(get("/checkout").param("listing", "abc").sessionAttr("userId", 9))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("bad-request"));
    }

    @Test
    void aCheckoutLinkWithNoListingShowsTheFriendlyPage() throws Exception {
        mockMvc.perform(get("/checkout").sessionAttr("userId", 9))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("bad-request"));
    }
}
