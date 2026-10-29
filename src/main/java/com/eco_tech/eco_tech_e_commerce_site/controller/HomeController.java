package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Shows the teammates' home page (templates/index.html) at localhost:8080. */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }
}
