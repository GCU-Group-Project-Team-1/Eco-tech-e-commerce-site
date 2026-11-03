package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.service.AuthService;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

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

class AccountControllerTest {

    private AuthService authService;
    private ListingService listingService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        listingService = mock(ListingService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AccountController(authService, listingService))
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    @Test
    void theAccountPageNeedsALogin() throws Exception {
        mockMvc.perform(get("/account"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void theAccountPageShowsYourDetailsAndYourListings() throws Exception {
        User user = new User();
        user.setId(2);
        user.setDisplayName("Alex");
        List<Listing> listings = List.of(new Listing());
        when(authService.getUser(2)).thenReturn(user);
        when(listingService.findBySeller(2)).thenReturn(listings);

        mockMvc.perform(get("/account").sessionAttr("userId", 2))
                .andExpect(view().name("account"))
                .andExpect(model().attribute("user", user))
                .andExpect(model().attribute("listings", listings));
    }

    @Test
    void removingAListingWithdrawsItAndGoesBackToTheAccountPage() throws Exception {
        mockMvc.perform(post("/account/listings/7/remove").sessionAttr("userId", 2))
                .andExpect(redirectedUrl("/account"));

        verify(listingService).withdraw(7, 2);
    }

    @Test
    void removingAListingNeedsALogin() throws Exception {
        mockMvc.perform(post("/account/listings/7/remove"))
                .andExpect(redirectedUrl("/login"));

        verify(listingService, never()).withdraw(anyInt(), anyInt());
    }
}
