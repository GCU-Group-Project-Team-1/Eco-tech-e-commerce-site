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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Controller
public class CheckoutController {

    private static final BigDecimal BUYER_PROTECTION = new BigDecimal("4.95");
    private static final BigDecimal DELIVERY = new BigDecimal("3.50");

    // e.g. G4 0BA, EH1 1YZ, SW1A 1AA (the space is optional)
    private static final Pattern UK_POSTCODE = Pattern.compile("[A-Za-z]{1,2}[0-9][A-Za-z0-9]? ?[0-9][A-Za-z]{2}");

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
                          @RequestParam(required = false) String firstName,
                          @RequestParam(required = false) String lastName,
                          @RequestParam(required = false) String address,
                          @RequestParam(required = false) String town,
                          @RequestParam(required = false) String postcode,
                          @RequestParam(required = false) String email,
                          HttpServletRequest request,
                          Model model) {

        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        Listing listing = fillSummary(listingId, userId, model);
        if (listing == null) return "checkout";      // fillSummary already set the error

        // check every field at once, so the page can mark each bad one in red
        String name = trim(firstName);
        String mail = trim(email);
        Map<String, String> errors = new LinkedHashMap<>();
        if (name.isEmpty() || name.length() > 60) errors.put("firstName", "Enter your first name (60 characters max).");
        if (trim(lastName).isEmpty() || trim(lastName).length() > 60) errors.put("lastName", "Enter your last name (60 characters max).");
        if (trim(address).isEmpty() || trim(address).length() > 255) errors.put("address", "Enter your address.");
        if (trim(town).isEmpty() || trim(town).length() > 100) errors.put("town", "Enter your town or city.");
        if (!UK_POSTCODE.matcher(trim(postcode)).matches()) errors.put("postcode", "Enter a UK postcode, e.g. G4 0BA.");
        if (!mail.contains("@") || !mail.contains(".") || mail.length() > 255) errors.put("email", "Enter a valid email address.");

        if (!errors.isEmpty()) {
            // send back what they typed so they only fix what's wrong
            Map<String, String> form = new HashMap<>();
            form.put("firstName", firstName);
            form.put("lastName", lastName);
            form.put("address", address);
            form.put("town", town);
            form.put("postcode", postcode);
            form.put("email", email);
            model.addAttribute("form", form);
            model.addAttribute("fieldErrors", errors);
            return "checkout";
        }

        // buy() fails if someone else got there first
        if (!listingService.buy(listingId, userId)) {
            model.addAttribute("error", "Sorry, that phone isn't available any more.");
            return "checkout";
        }

        model.addAttribute("firstName", name);
        model.addAttribute("email", mail);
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

    private static String trim(String text) {
        return text == null ? "" : text.trim();
    }
}
