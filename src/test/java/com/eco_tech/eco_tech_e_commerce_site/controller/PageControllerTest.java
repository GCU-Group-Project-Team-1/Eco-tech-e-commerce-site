package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.hamcrest.Matchers.hasEntry;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class PageControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PageController())
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    @Test
    void theTextPagesLoad() throws Exception {
        mockMvc.perform(get("/about")).andExpect(view().name("about"));
        mockMvc.perform(get("/help")).andExpect(view().name("help"));
        mockMvc.perform(get("/impact")).andExpect(view().name("impact"));
    }

    @Test
    void aFilledInContactFormSaysThanks() throws Exception {
        mockMvc.perform(post("/help")
                        .param("name", " Alex ").param("email", "alex@example.com")
                        .param("topic", "Selling a phone").param("message", "Hello"))
                .andExpect(view().name("help"))
                .andExpect(model().attribute("sentName", "Alex"))
                .andExpect(model().attributeDoesNotExist("fieldErrors"));
    }

    @Test
    void anEmptyContactFormGetsAMessageUnderEveryField() throws Exception {
        mockMvc.perform(post("/help"))
                .andExpect(view().name("help"))
                .andExpect(model().attribute("fieldErrors", Map.of(
                        "name", "Enter your name (60 characters max).",
                        "email", "Enter a valid email address.",
                        "topic", "Choose what we can help with.",
                        "message", "Enter your message.")))
                .andExpect(model().attributeDoesNotExist("sentName"));
    }

    @Test
    void aTopicThatIsNotInTheListIsRejected() throws Exception {
        mockMvc.perform(post("/help")
                        .param("name", "Alex").param("email", "alex@example.com")
                        .param("topic", "Free phones").param("message", "Hello"))
                .andExpect(model().attribute("fieldErrors", Map.of("topic", "Choose what we can help with.")));
    }

    @Test
    void aTooLongMessageIsRejectedAndWhatWasTypedIsKept() throws Exception {
        mockMvc.perform(post("/help")
                        .param("name", "Alex").param("email", "alex@example.com")
                        .param("topic", "Something else").param("message", "x".repeat(2001)))
                .andExpect(model().attribute("fieldErrors",
                        Map.of("message", "Your message can be 2000 characters at most.")))
                .andExpect(model().attribute("form", hasEntry("name", "Alex")));
    }
}
