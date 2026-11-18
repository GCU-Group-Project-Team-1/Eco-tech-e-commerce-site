package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.model.ConditionGrade;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingFilters;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class ListingControllerTest {

    private ListingService listingService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        listingService = mock(ListingService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ListingController(listingService))
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    private static Listing listing(int sellerId, Listing.Status status) {
        Listing listing = new Listing();
        listing.setId(5);
        User seller = new User();
        seller.setId(sellerId);
        listing.setSeller(seller);
        listing.setStatus(status);
        return listing;
    }

    // ---------- browse ----------

    @Test
    void browseShowsTheBrowsePageWithTheListings() throws Exception {
        when(listingService.search(any(), any(), any(), any(), any())).thenReturn(List.of(new Listing()));

        mockMvc.perform(get("/listings"))
                .andExpect(status().isOk())
                .andExpect(view().name("browse"))
                .andExpect(model().attributeExists("listings"));
    }

    @Test
    void browsePassesTheSearchBoxValuesToTheService() throws Exception {
        mockMvc.perform(get("/listings")
                        .param("keyword", "pixel").param("brand", "Google").param("maxPrice", "300"))
                .andExpect(status().isOk());

        verify(listingService).search(eq("pixel"), eq("Google"), eq(new BigDecimal("300")), isNull(), eq(ListingFilters.none()));
    }

    @Test
    void browsePassesTheSortChoiceToTheService() throws Exception {
        mockMvc.perform(get("/listings").param("sort", "price-low"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "price-low"));

        verify(listingService).search(isNull(), isNull(), isNull(), eq("price-low"), eq(ListingFilters.none()));
    }

    @Test
    void browseSendsTheSearchValuesBackSoTheFormCanKeepThem() throws Exception {
        mockMvc.perform(get("/listings")
                        .param("keyword", "pixel").param("brand", "Google")
                        .param("maxPrice", "300").param("sort", "eco"))
                .andExpect(model().attribute("keyword", "pixel"))
                .andExpect(model().attribute("brand", "Google"))
                .andExpect(model().attribute("maxPrice", "300"))
                .andExpect(model().attribute("sort", "eco"));
    }

    @Test
    void withNoSearchValuesTheFormStartsEmpty() throws Exception {
        mockMvc.perform(get("/listings"))
                .andExpect(model().attribute("maxPrice", ""))
                .andExpect(model().attributeDoesNotExist("sort"));
    }

    // ---------- refine results filters ----------

    @Test
    void browsePassesTheFiltersToTheService() throws Exception {
        mockMvc.perform(get("/listings")
                        .param("grade", "1").param("grade", "3")
                        .param("minEco", "75").param("minBattery", "90").param("storage", "128"))
                .andExpect(status().isOk());

        verify(listingService).search(isNull(), isNull(), isNull(), isNull(),
                eq(new ListingFilters(List.of(1, 3), 75, 90, 128)));
    }

    @Test
    void filterValuesThatAreNotNumbersAreIgnored() throws Exception {
        mockMvc.perform(get("/listings")
                        .param("grade", "abc").param("grade", "2")
                        .param("minEco", "lots").param("storage", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("browse"));

        verify(listingService).search(isNull(), isNull(), isNull(), isNull(),
                eq(new ListingFilters(List.of(2), null, null, null)));
    }

    @Test
    void aConditionTickedTwiceIsOnlySentOnce() throws Exception {
        mockMvc.perform(get("/listings").param("grade", "2").param("grade", "2"))
                .andExpect(status().isOk());

        verify(listingService).search(isNull(), isNull(), isNull(), isNull(),
                eq(new ListingFilters(List.of(2), null, null, null)));
    }

    @Test
    void browseSendsTheFilterChoicesBackSoTheyStayTicked() throws Exception {
        mockMvc.perform(get("/listings")
                        .param("grade", "1").param("minEco", "60").param("minBattery", "80").param("storage", "256"))
                .andExpect(model().attribute("selectedGrades", List.of(1)))
                .andExpect(model().attribute("minEco", 60))
                .andExpect(model().attribute("minBattery", 80))
                .andExpect(model().attribute("storage", 256));
    }

    @Test
    void browseGivesThePageTheConditionGradesForTheCheckboxes() throws Exception {
        ConditionGrade excellent = new ConditionGrade();
        excellent.setId(1);
        excellent.setName("Excellent");
        when(listingService.allGrades()).thenReturn(List.of(excellent));

        mockMvc.perform(get("/listings"))
                .andExpect(model().attribute("grades", List.of(excellent)))
                .andExpect(model().attribute("selectedGrades", List.of()));
    }

    // ---------- product page ----------

    @Test
    void aListingForSaleCanBeBoughtByAnyoneElse() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/listings/5").sessionAttr("userId", 9))
                .andExpect(view().name("product"))
                .andExpect(model().attribute("canBuy", true))
                .andExpect(model().attributeDoesNotExist("notice"));
    }

    @Test
    void aVisitorWhoIsntLoggedInCanStillSeeTheBuyButton() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/listings/5"))
                .andExpect(view().name("product"))
                .andExpect(model().attribute("canBuy", true));
    }

    @Test
    void sellersCantBuyTheirOwnListing() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.active));

        mockMvc.perform(get("/listings/5").sessionAttr("userId", 2))
                .andExpect(model().attribute("canBuy", false))
                .andExpect(model().attribute("notice", "This is your listing."));
    }

    @Test
    void aSoldListingCantBeBought() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.sold));

        mockMvc.perform(get("/listings/5").sessionAttr("userId", 9))
                .andExpect(model().attribute("canBuy", false))
                .andExpect(model().attribute("notice", "This phone has been sold."));
    }

    @Test
    void aDraftListingIsNotForSale() throws Exception {
        when(listingService.getById(5)).thenReturn(listing(2, Listing.Status.draft));

        mockMvc.perform(get("/listings/5").sessionAttr("userId", 9))
                .andExpect(model().attribute("canBuy", false))
                .andExpect(model().attribute("notice", "This phone isn't for sale right now."));
    }

    @Test
    void anUnknownListingSendsYouBackToBrowse() throws Exception {
        when(listingService.getById(99)).thenThrow(new IllegalArgumentException("No listing with id 99"));

        mockMvc.perform(get("/listings/99"))
                .andExpect(redirectedUrl("/listings"));
    }

    // ---------- sell form ----------

    @Test
    void theSellFormNeedsALogin() throws Exception {
        mockMvc.perform(get("/listings/new"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void theSellFormShowsTheDropdownListsWhenLoggedIn() throws Exception {
        mockMvc.perform(get("/listings/new").sessionAttr("userId", 2))
                .andExpect(view().name("sell"))
                .andExpect(model().attributeExists("models", "grades"));
    }

    @Test
    void postingTheSellFormNeedsALogin() throws Exception {
        mockMvc.perform(post("/listings")
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128")
                        .param("colour", "Blue").param("battery", "90").param("price", "199.99"))
                .andExpect(redirectedUrl("/login"));

        verify(listingService, never()).create(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void aValidListingSendsYouToItsNewPage() throws Exception {
        when(listingService.create(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(11);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128")
                        .param("colour", "Blue").param("battery", "90").param("price", "199.99")
                        .param("notes", "Nice"))
                .andExpect(redirectedUrl("/listings/11"));

        verify(listingService).create(2, 3, 2, 128, "Blue", 90, new BigDecimal("199.99"), "Nice");
    }

    @Test
    void aRejectedListingShowsTheFormAgainWithTheError() throws Exception {
        when(listingService.create(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Enter a colour."));

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128")
                        .param("colour", " ").param("battery", "90").param("price", "199.99"))
                .andExpect(view().name("sell"))
                .andExpect(model().attribute("error", "Enter a colour."))
                .andExpect(model().attributeExists("models", "grades"));
    }
}
