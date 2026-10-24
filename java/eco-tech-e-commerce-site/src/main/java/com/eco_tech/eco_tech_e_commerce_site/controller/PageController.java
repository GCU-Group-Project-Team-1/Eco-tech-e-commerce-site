package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Pages that just show a template. Each route here matches a link in the HTML.
 * login, signup, account and checkout are placeholders: replace them with real
 * controllers when those features are built.
 */
@Controller
public class PageController {

    @GetMapping("/about")    public String about()    { return "about"; }
    @GetMapping("/help")     public String help()     { return "help"; }
    @GetMapping("/impact")   public String impact()   { return "impact"; }

    @GetMapping("/login")    public String login()    { return "login"; }
    @GetMapping("/signup")   public String signup()   { return "signup"; }
    @GetMapping("/account")  public String account()  { return "account"; }
    @GetMapping("/checkout") public String checkout() { return "checkout"; }
}
