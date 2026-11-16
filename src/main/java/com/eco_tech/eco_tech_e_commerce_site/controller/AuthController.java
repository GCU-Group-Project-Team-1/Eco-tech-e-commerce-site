package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.service.AuthService;
import com.eco_tech.eco_tech_e_commerce_site.service.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletRequest request,
                        Model model) {

        User user = authService.login(email, password);
        if (user == null) {
            model.addAttribute("error", "Wrong email or password.");
            model.addAttribute("email", email);
            return "login";
        }
        SessionUser.logIn(request, user);
        return "redirect:/account";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String displayName,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         HttpServletRequest request,
                         Model model) {
        try {
            User user = authService.signUp(displayName, email, password, confirmPassword);
            SessionUser.logIn(request, user);
            return "redirect:/account";
        } catch (ValidationException e) {
            model.addAttribute("fieldErrors", e.fieldErrors());
            model.addAttribute("displayName", displayName);
            model.addAttribute("email", email);
            return "signup";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("displayName", displayName);
            model.addAttribute("email", email);
            return "signup";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        SessionUser.logOut(request);
        return "redirect:/";
    }
}
