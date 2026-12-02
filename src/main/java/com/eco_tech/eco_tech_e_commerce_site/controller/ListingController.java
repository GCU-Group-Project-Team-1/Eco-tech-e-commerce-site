package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.PhoneModel;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingFilters;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.NewListing;
import com.eco_tech.eco_tech_e_commerce_site.service.PriceWarningException;
import com.eco_tech.eco_tech_e_commerce_site.service.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    // /listings or /listings?keyword=pixel&brand=Google&maxPrice=300&sort=price-low
    //   plus the "Refine results" filters: &grade=1&grade=2&minEco=75&minBattery=90&storage=128
    @GetMapping
    public String showListings(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String brand,
                               @RequestParam(required = false, name = "maxPrice") String maxPriceText,
                               @RequestParam(required = false) String sort,
                               @RequestParam(required = false, name = "grade") List<String> gradeTexts,
                               @RequestParam(required = false, name = "minEco") String minEcoText,
                               @RequestParam(required = false, name = "minBattery") String minBatteryText,
                               @RequestParam(required = false, name = "storage") String storageText,
                               Model model) {

        // a max price or filter value that isn't a number (e.g. ?maxPrice=abc) is just ignored
        BigDecimal maxPrice = toDecimal(maxPriceText);
        List<Integer> gradeIds = new ArrayList<>();
        if (gradeTexts != null) {
            for (String text : gradeTexts) {
                Integer id = toInt(text);
                if (id != null && !gradeIds.contains(id)) gradeIds.add(id);
            }
        }
        ListingFilters filters = new ListingFilters(gradeIds, toInt(minEcoText), toInt(minBatteryText), toInt(storageText));

        model.addAttribute("listings", listingService.search(keyword, brand, maxPrice, sort, filters));
        model.addAttribute("grades", listingService.allGrades());   // the condition checkboxes
        model.addAttribute("storageSizes", listingService.storageSizes());   // the storage dropdown, from the listings

        // send the choices back so the form still shows what was picked
        model.addAttribute("keyword", keyword);
        model.addAttribute("brand", brand);
        model.addAttribute("maxPrice", maxPrice == null ? "" : maxPrice.toPlainString());
        model.addAttribute("sort", sort);
        model.addAttribute("selectedGrades", filters.gradeIds());
        model.addAttribute("minEco", filters.minEco());
        model.addAttribute("minBattery", filters.minBattery());
        model.addAttribute("storage", filters.storageGb());
        return "browse";
    }

    @GetMapping("/{id}")
    public String showListing(@PathVariable Integer id, HttpServletRequest request, Model model) {
        Listing listing;
        try {
            listing = listingService.getById(id);
        } catch (IllegalArgumentException e) {
            return "redirect:/listings";
        }

        Integer userId = SessionUser.id(request);
        boolean mine = userId != null && userId.equals(listing.getSeller().getId());
        boolean forSale = listing.getStatus() == Listing.Status.active;

        String notice = null;
        if (mine) notice = "This is your listing.";
        else if (listing.getStatus() == Listing.Status.sold) notice = "This phone has been sold.";
        else if (!forSale) notice = "This phone isn't for sale right now.";

        model.addAttribute("listing", listing);
        model.addAttribute("canBuy", forSale && !mine);
        model.addAttribute("notice", notice);
        return "product";
    }

    // ---------- selling: step 1, pick your phone (or say it isn't listed) ----------

    @GetMapping("/new")
    public String sellStart(HttpServletRequest request, Model model) {
        if (SessionUser.id(request) == null) return "redirect:/login";

        model.addAttribute("modelsByBrand", modelsByBrand());
        return "sell-start";
    }

    // ---------- step 2a: a phone from our list, with only the options it came with ----------

    @GetMapping("/new/phone")
    public String sellKnownPhone(@RequestParam(name = "model", required = false) String modelText,
                                 HttpServletRequest request, Model model) {
        if (SessionUser.id(request) == null) return "redirect:/login";

        PhoneModel phone = listingService.getModel(toInt(modelText));
        if (phone == null) {
            model.addAttribute("fieldErrors", Map.of("model", "Choose your phone from the list."));
            model.addAttribute("modelsByBrand", modelsByBrand());
            return "sell-start";
        }
        addFormData(model, phone);
        return "sell";
    }

    // ---------- step 2b: a phone that isn't in our list, typed in by the seller ----------

    @GetMapping("/new/other")
    public String sellOtherPhone(HttpServletRequest request, Model model) {
        if (SessionUser.id(request) == null) return "redirect:/login";

        addFormData(model, null);
        return "sell";
    }

    // ---------- both forms post here ----------

    @PostMapping
    // every field arrives as text: a blank or non-number value becomes null,
    // and ListingService then says what's wrong with it next to that field
    public String createListing(@RequestParam(required = false) String modelId,
                                @RequestParam(required = false) String customBrand,
                                @RequestParam(required = false) String customModel,
                                @RequestParam(required = false) String storageGb,
                                @RequestParam(required = false) String storageOther,
                                @RequestParam(required = false) String ramGb,
                                @RequestParam(required = false) String colour,
                                @RequestParam(required = false) String gradeId,
                                @RequestParam(required = false) String battery,
                                @RequestParam(required = false) String price,
                                @RequestParam(required = false) String notes,
                                @RequestParam(required = false) String confirmPrice,
                                @RequestParam(required = false) String hasCharger,
                                @RequestParam(required = false) String plasticFreePackaging,
                                HttpServletRequest request,
                                Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        // a phone from our list: make sure it really is one, or start again
        PhoneModel phone = null;
        if (modelId != null && !modelId.isBlank()) {
            phone = listingService.getModel(toInt(modelId));
            if (phone == null) return "redirect:/listings/new";
        }

        // "Other" storage means the size is in the box next to the dropdown
        Integer storage = "other".equals(storageGb) ? toInt(storageOther) : toInt(storageGb);

        NewListing in = new NewListing(
                phone == null ? null : phone.getId(),
                phone == null ? customBrand : null,
                phone == null ? customModel : null,
                storage, toInt(ramGb), colour, toInt(gradeId), toInt(battery), toDecimal(price), notes,
                "yes".equals(confirmPrice),
                "yes".equals(hasCharger), "yes".equals(plasticFreePackaging));   // the "What's included" boxes

        try {
            Integer id = listingService.create(userId, in);
            return "redirect:/listings/" + id;
        } catch (ValidationException e) {
            model.addAttribute("fieldErrors", e.fieldErrors());
        } catch (PriceWarningException e) {
            model.addAttribute("priceWarning", e.getMessage());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        // show the form again with what the seller typed, so they only fix what's wrong
        Map<String, String> form = new HashMap<>();
        form.put("customBrand", customBrand);
        form.put("customModel", customModel);
        form.put("storageGb", storageGb);
        form.put("storageOther", storageOther);
        form.put("ramGb", ramGb);
        form.put("colour", colour);
        form.put("gradeId", gradeId);
        form.put("battery", battery);
        form.put("price", price);
        form.put("notes", notes);
        form.put("hasCharger", hasCharger);
        form.put("plasticFreePackaging", plasticFreePackaging);
        model.addAttribute("form", form);
        addFormData(model, phone);
        return "sell";
    }

    // the sell form for a phone from our list (phone) or one the seller types in (phone = null)
    private void addFormData(Model model, PhoneModel phone) {
        model.addAttribute("phone", phone);
        model.addAttribute("grades", listingService.allGrades());

        // storage sizes from the dataset for that phone, or the usual sizes; "Other" is always offered too
        List<Integer> sizes = phone == null || phone.getStorageList().isEmpty()
                ? ListingService.STANDARD_STORAGE
                : phone.getStorageList();
        model.addAttribute("storageChoices", sizes);
        model.addAttribute("ramChoices", phone == null || phone.getRamList().isEmpty()
                ? List.of(2, 3, 4, 6, 8, 12, 16)
                : phone.getRamList());
    }

    // all our phones, grouped by brand for the dropdown on step 1
    private Map<String, List<PhoneModel>> modelsByBrand() {
        Map<String, List<PhoneModel>> byBrand = new LinkedHashMap<>();
        for (PhoneModel m : listingService.allModels()) {
            byBrand.computeIfAbsent(m.getBrand(), b -> new ArrayList<>()).add(m);
        }
        return byBrand;
    }

    private static Integer toInt(String text) {
        try {
            return text == null || text.isBlank() ? null : Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal toDecimal(String text) {
        try {
            return text == null || text.isBlank() ? null : new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
