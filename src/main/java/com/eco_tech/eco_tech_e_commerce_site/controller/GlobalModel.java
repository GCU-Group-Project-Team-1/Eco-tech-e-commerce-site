package com.eco_tech.eco_tech_e_commerce_site.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// puts the logged in name on every page so the header can use it
@ControllerAdvice
public class GlobalModel {

    @ModelAttribute("userName")
    public String userName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (String) session.getAttribute("userName");
    }
}
