package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
public class CheckoutController {

    private static final BigDecimal BUYER_PROTECTION = new BigDecimal("4.95");
    private static final BigDecimal DELIVERY = new BigDecimal("3.50");

    private final ListingService listingService;

    public CheckoutController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping("/checkout")
    public String checkout(@RequestParam("listing") Integer listingId,
                           HttpServletRequest request,
                           Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        fillSummary(listingId, userId, model);
        return "checkout";
    }

    // no orders or payments tables yet, so the delivery details aren't saved
    // and no money is taken, this just marks the phone as sold
    @PostMapping("/checkout")
    public String confirm(@RequestParam Integer listingId,
                          @RequestParam String firstName,
                          @RequestParam String email,
                          HttpServletRequest request,
                          Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        Listing listing = fillSummary(listingId, userId, model);
        if (listing == null) return "checkout";      // fillSummary already set the error

        // buy() fails if someone else got there first
        if (!listingService.buy(listingId, userId)) {
            model.addAttribute("error", "Sorry, that phone isn't available any more.");
            return "checkout";
        }

        model.addAttribute("firstName", firstName);
        model.addAttribute("email", email);
        model.addAttribute("orderRef", "EC-" + String.format("%05d", listingId));
        return "checkout-done";
    }

    // loads the listing and the price breakdown, returns null if it can't be bought
    private Listing fillSummary(Integer listingId, Integer userId, Model model) {
        Listing listing;
        try {
            listing = listingService.getById(listingId);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "We couldn't find that phone.");
            return null;
        }

        model.addAttribute("listing", listing);
        model.addAttribute("protection", BUYER_PROTECTION);
        model.addAttribute("delivery", DELIVERY);
        model.addAttribute("total", listing.getPrice().add(BUYER_PROTECTION).add(DELIVERY));

        if (listing.getSeller().getId().equals(userId)) {
            model.addAttribute("error", "You can't buy your own listing.");
            return null;
        }
        if (listing.getStatus() != Listing.Status.active) {
            model.addAttribute("error", "Sorry, that phone isn't available any more.");
            return null;
        }
        return listing;
    }
}
