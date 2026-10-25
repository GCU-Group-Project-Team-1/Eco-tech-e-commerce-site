package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// pages that are just text, nothing from the db
@Controller
public class PageController {

    @GetMapping("/about")  public String about()  { return "about"; }
    @GetMapping("/help")   public String help()   { return "help"; }
    @GetMapping("/impact") public String impact() { return "impact"; }
}
