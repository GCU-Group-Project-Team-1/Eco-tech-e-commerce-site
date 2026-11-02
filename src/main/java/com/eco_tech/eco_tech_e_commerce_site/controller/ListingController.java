package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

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
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam(required = false) String sort,
                               Model model) {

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
    public String createListing(@RequestParam Integer modelId,
                                @RequestParam Integer gradeId,
                                @RequestParam Integer storageGb,
                                @RequestParam String colour,
                                @RequestParam Integer battery,
                                @RequestParam BigDecimal price,
                                @RequestParam(required = false) String notes,
                                HttpServletRequest request,
                                Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        try {
            Integer id = listingService.create(userId, modelId, gradeId, storageGb, colour, battery, price, notes);
            return "redirect:/listings/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            addFormLists(model);
            return "sell";
        }
    }

    private void addFormLists(Model model) {
        model.addAttribute("models", listingService.allModels());
        model.addAttribute("grades", listingService.allGrades());
    }
}
