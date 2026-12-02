package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.PhoneModel;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.model.ConditionGrade;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingFilters;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.NewListing;
import com.eco_tech.eco_tech_e_commerce_site.service.PriceWarningException;
import com.eco_tech.eco_tech_e_commerce_site.service.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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

    @Test
    void browseGivesThePageTheStorageSizesFromTheListings() throws Exception {
        // 200 stands for a size a seller typed in with "Other" on the sell form
        when(listingService.storageSizes()).thenReturn(List.of(64, 128, 200));

        mockMvc.perform(get("/listings").param("storage", "200"))
                .andExpect(model().attribute("storageSizes", List.of(64, 128, 200)))
                .andExpect(model().attribute("storage", 200));

        verify(listingService).search(isNull(), isNull(), isNull(), isNull(),
                eq(new ListingFilters(List.of(), null, null, 200)));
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

    private static PhoneModel iphone13() {
        PhoneModel phone = new PhoneModel();
        phone.setId(3);
        phone.setBrand("Apple");
        phone.setModelName("iPhone 13");
        phone.setColours("Midnight, Starlight");
        phone.setRamOptions("4GB");
        phone.setStorageOptions("128 / 256");
        return phone;
    }

    @Test
    void theSellFormNeedsALogin() throws Exception {
        mockMvc.perform(get("/listings/new")).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/listings/new/phone").param("model", "3")).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/listings/new/other")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void stepOneListsOurPhonesGroupedByBrand() throws Exception {
        PhoneModel pixel = new PhoneModel();
        pixel.setId(7);
        pixel.setBrand("Google");
        pixel.setModelName("Pixel 8");
        when(listingService.allModels()).thenReturn(List.of(iphone13(), pixel));

        mockMvc.perform(get("/listings/new").sessionAttr("userId", 2))
                .andExpect(view().name("sell-start"))
                .andExpect(model().attribute("modelsByBrand", org.hamcrest.Matchers.aMapWithSize(2)));
    }

    @Test
    void choosingAPhoneShowsTheFormWithItsOwnOptions() throws Exception {
        when(listingService.getModel(3)).thenReturn(iphone13());

        mockMvc.perform(get("/listings/new/phone").param("model", "3").sessionAttr("userId", 2))
                .andExpect(view().name("sell"))
                .andExpect(model().attribute("storageChoices", List.of(128, 256)))
                .andExpect(model().attribute("ramChoices", List.of(4)))
                .andExpect(model().attributeExists("phone", "grades"));
    }

    @Test
    void notChoosingAPhoneKeepsYouOnStepOne() throws Exception {
        mockMvc.perform(get("/listings/new/phone").param("model", "abc").sessionAttr("userId", 2))
                .andExpect(view().name("sell-start"))
                .andExpect(model().attribute("fieldErrors", Map.of("model", "Choose your phone from the list.")));
    }

    @Test
    void aPhoneNotInOurListGetsTheFullForm() throws Exception {
        mockMvc.perform(get("/listings/new/other").sessionAttr("userId", 2))
                .andExpect(view().name("sell"))
                .andExpect(model().attribute("phone", org.hamcrest.Matchers.nullValue()))
                .andExpect(model().attribute("storageChoices", ListingService.STANDARD_STORAGE));
    }

    @Test
    void postingTheSellFormNeedsALogin() throws Exception {
        mockMvc.perform(post("/listings")
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128")
                        .param("colour", "Midnight").param("battery", "90").param("price", "199.99"))
                .andExpect(redirectedUrl("/login"));

        verify(listingService, never()).create(any(), any());
    }

    @Test
    void aValidListingForAPhoneFromOurListSendsYouToItsNewPage() throws Exception {
        when(listingService.getModel(3)).thenReturn(iphone13());
        when(listingService.create(any(), any())).thenReturn(11);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128").param("ramGb", "4")
                        .param("colour", "Midnight").param("battery", "90").param("price", "199.99")
                        .param("notes", "Nice"))
                .andExpect(redirectedUrl("/listings/11"));

        verify(listingService).create(2, new NewListing(3, null, null, 128, 4, "Midnight", 2, 90,
                new BigDecimal("199.99"), "Nice", false));
    }

    @Test
    void aPhoneNotInOurListIsSentWithItsTypedInNameAndOtherStorage() throws Exception {
        when(listingService.create(any(), any())).thenReturn(12);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("customBrand", "Sony").param("customModel", "Xperia 5 V")
                        .param("storageGb", "other").param("storageOther", "32")
                        .param("gradeId", "2").param("colour", "Black").param("battery", "90").param("price", "150"))
                .andExpect(redirectedUrl("/listings/12"));

        verify(listingService).create(2, new NewListing(null, "Sony", "Xperia 5 V", 32, null, "Black", 2, 90,
                new BigDecimal("150"), null, false));
    }

    @Test
    void anUnknownPhoneIdSendsYouBackToStepOne() throws Exception {
        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "999").param("gradeId", "2").param("storageGb", "128")
                        .param("colour", "Midnight").param("battery", "90").param("price", "199.99"))
                .andExpect(redirectedUrl("/listings/new"));

        verify(listingService, never()).create(any(), any());
    }

    @Test
    void aHighPriceShowsTheWarningAndKeepsTheForm() throws Exception {
        when(listingService.getModel(3)).thenReturn(iphone13());
        when(listingService.create(any(), any()))
                .thenThrow(new PriceWarningException(new BigDecimal("400.00"), new BigDecimal("360.00")));

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128").param("ramGb", "4")
                        .param("colour", "Midnight").param("battery", "90").param("price", "399"))
                .andExpect(view().name("sell"))
                .andExpect(model().attributeExists("priceWarning", "phone"))
                .andExpect(model().attribute("form", org.hamcrest.Matchers.hasEntry("price", "399")));
    }

    @Test
    void tickingListItAnywayIsPassedOn() throws Exception {
        when(listingService.getModel(3)).thenReturn(iphone13());
        when(listingService.create(any(), any())).thenReturn(11);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128").param("ramGb", "4")
                        .param("colour", "Midnight").param("battery", "90").param("price", "399")
                        .param("confirmPrice", "yes"))
                .andExpect(redirectedUrl("/listings/11"));

        verify(listingService).create(2, new NewListing(3, null, null, 128, 4, "Midnight", 2, 90,
                new BigDecimal("399"), null, true));
    }

    @Test
    void aRejectedListingShowsTheFormAgainWithTheError() throws Exception {
        when(listingService.create(any(), any())).thenThrow(new IllegalArgumentException("Something went wrong."));

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("customBrand", "Sony").param("customModel", "Xperia").param("gradeId", "2")
                        .param("storageGb", "128").param("colour", "Black").param("battery", "90").param("price", "199.99"))
                .andExpect(view().name("sell"))
                .andExpect(model().attribute("error", "Something went wrong."))
                .andExpect(model().attributeExists("grades", "storageChoices"));
    }

    // ---------- "What's included" boxes (sustainability score) ----------

    @Test
    void theWhatsIncludedBoxesArePassedOn() throws Exception {
        when(listingService.getModel(3)).thenReturn(iphone13());
        when(listingService.create(any(), any())).thenReturn(11);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128").param("ramGb", "4")
                        .param("colour", "Midnight").param("battery", "90").param("price", "199.99")
                        .param("hasCharger", "yes").param("plasticFreePackaging", "yes"))
                .andExpect(redirectedUrl("/listings/11"));

        verify(listingService).create(2, new NewListing(3, null, null, 128, 4, "Midnight", 2, 90,
                new BigDecimal("199.99"), null, false, true, true));
    }

    @Test
    void unTickedBoxesAreSentAsNo() throws Exception {
        when(listingService.getModel(3)).thenReturn(iphone13());
        when(listingService.create(any(), any())).thenReturn(11);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("modelId", "3").param("gradeId", "2").param("storageGb", "128").param("ramGb", "4")
                        .param("colour", "Midnight").param("battery", "90").param("price", "199.99")
                        .param("hasCharger", "yes"))
                .andExpect(redirectedUrl("/listings/11"));

        verify(listingService).create(2, new NewListing(3, null, null, 128, 4, "Midnight", 2, 90,
                new BigDecimal("199.99"), null, false, true, false));
    }

    @Test
    void tickedBoxesStayTickedWhenTheFormComesBack() throws Exception {
        when(listingService.create(any(), any()))
                .thenThrow(new ValidationException(Map.of("price", "Enter a price above 0.")));

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("customBrand", "Sony").param("customModel", "Xperia").param("gradeId", "2")
                        .param("storageGb", "128").param("colour", "Black").param("battery", "90").param("price", "0")
                        .param("plasticFreePackaging", "yes"))
                .andExpect(view().name("sell"))
                .andExpect(model().attribute("form", org.hamcrest.Matchers.hasEntry("plasticFreePackaging", "yes")));
    }

    // ---------- checking what was typed ----------

    @Test
    void aMaxPriceThatIsNotANumberIsIgnored() throws Exception {
        mockMvc.perform(get("/listings").param("maxPrice", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("browse"))
                .andExpect(model().attribute("maxPrice", ""));

        verify(listingService).search(isNull(), isNull(), isNull(), isNull(), eq(ListingFilters.none()));
    }

    @Test
    void aBatteryValueThatIsNotANumberIsPassedOnAsMissing() throws Exception {
        when(listingService.create(any(), any())).thenReturn(11);

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("customBrand", "Sony").param("customModel", "Xperia").param("gradeId", "2")
                        .param("storageGb", "128").param("colour", "Black").param("battery", "abc").param("price", "199.99"));

        verify(listingService).create(2, new NewListing(null, "Sony", "Xperia", 128, null, "Black", 2, null,
                new BigDecimal("199.99"), null, false));
    }

    @Test
    void badFieldsAreSentBackWithWhatTheSellerTyped() throws Exception {
        when(listingService.create(any(), any()))
                .thenThrow(new ValidationException(Map.of(
                        "colour", "Choose a colour.",
                        "price", "Enter a price above 0.")));

        mockMvc.perform(post("/listings").sessionAttr("userId", 2)
                        .param("customBrand", "Sony").param("customModel", "Xperia").param("gradeId", "2")
                        .param("storageGb", "128").param("colour", " ").param("battery", "90").param("price", "0"))
                .andExpect(view().name("sell"))
                .andExpect(model().attribute("fieldErrors", Map.of(
                        "colour", "Choose a colour.",
                        "price", "Enter a price above 0.")))
                .andExpect(model().attribute("form", org.hamcrest.Matchers.hasEntry("battery", "90")))
                .andExpect(model().attributeExists("grades"));
    }
}
