package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    // /listings or /listings?keyword=pixel&brand=Google&maxPrice=300&sort=price-low
    @GetMapping
    public String showListings(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String brand,
                               @RequestParam(required = false, name = "maxPrice") String maxPriceText,
                               @RequestParam(required = false) String sort,
                               Model model) {

        // a max price that isn't a number (e.g. ?maxPrice=abc) is just ignored
        BigDecimal maxPrice = toDecimal(maxPriceText);

        model.addAttribute("listings", listingService.search(keyword, brand, maxPrice, sort));

        // send the choices back so the form still shows what was picked
        model.addAttribute("keyword", keyword);
        model.addAttribute("brand", brand);
        model.addAttribute("maxPrice", maxPrice == null ? "" : maxPrice.toPlainString());
        model.addAttribute("sort", sort);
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
