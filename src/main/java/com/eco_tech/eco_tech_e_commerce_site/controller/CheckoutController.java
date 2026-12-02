package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import com.eco_tech.eco_tech_e_commerce_site.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
public class CheckoutController {

    // the fees live in PaymentService so the page and Stripe always show the same amounts
    private static final BigDecimal BUYER_PROTECTION = PaymentService.BUYER_PROTECTION;
    private static final BigDecimal DELIVERY = PaymentService.DELIVERY;

    private final ListingService listingService;

    public CheckoutController(ListingService listingService) {
        this.listingService = listingService;
    }

    // Showing the page is all this class does now. Paying happens in StripeCheckoutController
    // (POST /checkout/stripe), so a phone is only marked sold after Stripe confirms the payment.
    // "problem" is set when the form was sent back because a detail was missing, too long or the wrong format.
    // StripeCheckoutController also sends "fieldErrors" (a message per box) and "form" (what was typed)
    // as flash attributes, so they land in the model here without going in the address bar.
    @GetMapping("/checkout")
    public String checkout(@RequestParam("listing") Integer listingId,
                           @RequestParam(value = "problem", required = false) String problem,
                           HttpServletRequest request,
                           Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        fillSummary(listingId, userId, model);

        String message = problemMessage(problem);
        if (message != null) model.addAttribute("formError", message);
        return "checkout";
    }

    private static String problemMessage(String problem) {
        if (problem == null) return null;
        return switch (problem) {
            case "too-long" -> "One of your details is too long. Please shorten it and try again.";
            case "missing" -> "Please fill in every box.";
            case "invalid" -> "Some of your details need fixing. Check the boxes marked below.";
            default -> null;
        };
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