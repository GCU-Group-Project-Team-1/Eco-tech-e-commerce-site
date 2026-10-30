package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.RedirectView;

// the controller tests don't draw any pages, they only check the view name that comes back.
// but "redirect:/login" has to turn into a real redirect, or redirectedUrl() has nothing to check.
final class TestViews {

    private TestViews() {
    }

    static ViewResolver resolver() {
        return (viewName, locale) -> {
            if (viewName.startsWith("redirect:")) {
                return new RedirectView(viewName.substring("redirect:".length()), true);
            }
            return (model, request, response) -> { };   // any other page: draw nothing
        };
    }
}
