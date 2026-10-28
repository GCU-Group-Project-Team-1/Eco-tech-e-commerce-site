package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.service.AuthService;
import com.eco_tech.eco_tech_e_commerce_site.service.ListingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AccountController {

    private final AuthService authService;
    private final ListingService listingService;

    public AccountController(AuthService authService, ListingService listingService) {
        this.authService = authService;
        this.listingService = listingService;
    }

    @GetMapping("/account")
    public String account(HttpServletRequest request, Model model) {
        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        model.addAttribute("user", authService.getUser(userId));
        model.addAttribute("listings", listingService.findBySeller(userId));
        return "account";
    }

    @PostMapping("/account/listings/{id}/remove")
    public String removeListing(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = SessionUser.id(request);
        if (userId == null) return "redirect:/login";

        listingService.withdraw(id, userId);
        return "redirect:/account";
    }
}
