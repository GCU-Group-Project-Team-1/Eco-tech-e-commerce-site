package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingFilters;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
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

    @GetMapping("/new")
    public String sellForm(HttpServletRequest request, Model model) {
        if (SessionUser.id(request) == null) return "redirect:/login";

        addFormLists(model);
        return "sell";
    }

    @PostMapping
    // every field arrives as text: a blank or non-number value becomes null,
    // and ListingService then says what's wrong with it next to that field
    public String createListing(@RequestParam(required = false) String modelId,
                                @RequestParam(required = false) String gradeId,
                                @RequestParam(required = false) String storageGb,
                                @RequestParam(required = false) String colour,
                                @RequestParam(required = false) String battery,
                                @RequestParam(required = false) String price,
                                @RequestParam(required = false) String notes,
                                HttpServletRequest request,
                                Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        try {
            Integer id = listingService.create(userId, toInt(modelId), toInt(gradeId), toInt(storageGb),
                    colour, toInt(battery), toDecimal(price), notes);
            return "redirect:/listings/" + id;
        } catch (ValidationException e) {
            model.addAttribute("fieldErrors", e.fieldErrors());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        // show the form again with what the seller typed, so they only fix what's wrong
        Map<String, String> form = new HashMap<>();
        form.put("modelId", modelId);
        form.put("gradeId", gradeId);
        form.put("storageGb", storageGb);
        form.put("colour", colour);
        form.put("battery", battery);
        form.put("price", price);
        form.put("notes", notes);
        model.addAttribute("form", form);
        addFormLists(model);
        return "sell";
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

    private void addFormLists(Model model) {
        model.addAttribute("models", listingService.allModels());
        model.addAttribute("grades", listingService.allGrades());
    }
}
