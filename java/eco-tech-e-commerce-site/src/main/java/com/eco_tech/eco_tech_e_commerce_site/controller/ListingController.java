package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Pages and forms for listings. Controllers only take the request and pick the page;
 * the logic is in ListingService.
 * "testuser" is a temporary stand-in until login exists.
 */
@Controller
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    /** GET /listings  or  /listings?keyword=iphone&brand=Apple&maxPrice=300 */
    @GetMapping
    public String showListings(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String brand,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               Model model) {

        model.addAttribute("listings", listingService.search(keyword, brand, maxPrice));
        return "browse";                    // templates/browse.html
    }

    /** GET /listings/5 */
    @GetMapping("/{id}")
    public String showListing(@PathVariable Integer id, Model model) {

        model.addAttribute("listing", listingService.getById(id));
        return "product";                   // templates/product.html
    }

    /** GET /listings/new  (the empty sell form) */
    @GetMapping("/new")
    public String showCreateForm() {
        return "sell";                      // templates/sell.html
    }

    /** POST /listings  (sell form submitted) */
    @PostMapping
    public String createListing(@RequestParam String brand,
                                @RequestParam String model,
                                @RequestParam(required = false) String storage,
                                @RequestParam(required = false) String colour,
                                @RequestParam String condition,
                                @RequestParam(required = false) Integer battery,
                                @RequestParam BigDecimal price) {

        Integer id = listingService.create(brand, model, storage, colour, condition, battery, price, "testuser");
        return "redirect:/listings/" + id;
    }

    /** POST /listings/5/bid */
    @PostMapping("/{id}/bid")
    public String placeBid(@PathVariable Integer id, @RequestParam BigDecimal amount) {

        listingService.placeBid(id, amount, "testuser");
        return "redirect:/listings/" + id;
    }
}
