package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// pages that are just text, nothing from the db
@Controller
public class PageController {

    // the choices in the help page's "What can we help with?" list
    static final List<String> HELP_TOPICS =
            List.of("Buying a phone", "Selling a phone", "Payment or order", "Something else");

    @GetMapping("/about")  public String about()  { return "about"; }
    @GetMapping("/help")   public String help()   { return "help"; }
    @GetMapping("/impact") public String impact() { return "impact"; }

    // The contact form is a prototype: it checks what was typed but doesn't send or save anything yet
    @PostMapping("/help")
    public String contact(@RequestParam(required = false) String name,
                          @RequestParam(required = false) String email,
                          @RequestParam(required = false) String topic,
                          @RequestParam(required = false) String message,
                          Model model) {

        String cleanName = trim(name);
        String mail = trim(email);
        Map<String, String> errors = new LinkedHashMap<>();
        if (cleanName.isEmpty() || cleanName.length() > 60) errors.put("name", "Enter your name (60 characters max).");
        if (!mail.contains("@") || !mail.contains(".") || mail.length() > 255) errors.put("email", "Enter a valid email address.");
                if (topic == null || !HELP_TOPICS.contains(topic)) errors.put("topic", "Choose what we can help with.");
        if (trim(message).isEmpty()) {
            errors.put("message", "Enter your message.");
        } else if (trim(message).length() > 2000) {
            errors.put("message", "Your message can be 2000 characters at most.");
        }

        if (!errors.isEmpty()) {
            // send back what they typed so they only fix what's wrong
            Map<String, String> form = new HashMap<>();
            form.put("name", name);
            form.put("email", email);
            form.put("topic", topic);
            form.put("message", message);
            model.addAttribute("form", form);
            model.addAttribute("fieldErrors", errors);
            return "help";
        }

        model.addAttribute("sentName", cleanName);
        return "help";
    }

    private static String trim(String text) {
        return text == null ? "" : text.trim();
    }
}
