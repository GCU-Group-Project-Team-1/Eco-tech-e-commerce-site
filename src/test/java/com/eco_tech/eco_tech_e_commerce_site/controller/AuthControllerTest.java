package com.eco_tech.eco_tech_e_commerce_site.controller;

import com.eco_tech.eco_tech_e_commerce_site.model.User;
import com.eco_tech.eco_tech_e_commerce_site.service.AuthService;
import com.eco_tech.eco_tech_e_commerce_site.service.ValidationException;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class AuthControllerTest {

    private AuthService authService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
                .setViewResolvers(TestViews.resolver())
                .build();
    }

    private static User user() {
        User user = new User();
        user.setId(3);
        user.setDisplayName("Alex");
        return user;
    }

    @Test
    void theLoginAndSignupPagesLoad() throws Exception {
        mockMvc.perform(get("/login")).andExpect(view().name("login"));
        mockMvc.perform(get("/signup")).andExpect(view().name("signup"));
    }

    // ---------- login ----------

    @Test
    void aWrongLoginShowsTheFormAgainWithAnError() throws Exception {
        when(authService.login("a@b.com", "bad")).thenReturn(null);

        mockMvc.perform(post("/login").param("email", "a@b.com").param("password", "bad"))
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", "Wrong email or password."))
                .andExpect(model().attribute("email", "a@b.com"));
    }

    @Test
    void aRightLoginStartsASessionAndGoesToTheAccountPage() throws Exception {
        when(authService.login("a@b.com", "good-password")).thenReturn(user());

        MvcResult result = mockMvc.perform(post("/login")
                        .param("email", "a@b.com").param("password", "good-password"))
                .andExpect(redirectedUrl("/account"))
                .andReturn();

        HttpSession session = result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        assertThat(session.getAttribute("userId")).isEqualTo(3);
        assertThat(session.getAttribute("userName")).isEqualTo("Alex");
    }

    // ---------- signup ----------

    @Test
    void aGoodSignupLogsYouInAndGoesToTheAccountPage() throws Exception {
        when(authService.signUp("Alex", "a@b.com", "password1", "password1")).thenReturn(user());

        MvcResult result = mockMvc.perform(post("/signup")
                        .param("displayName", "Alex").param("email", "a@b.com")
                        .param("password", "password1").param("confirmPassword", "password1"))
                .andExpect(redirectedUrl("/account"))
                .andReturn();

        assertThat(result.getRequest().getSession(false).getAttribute("userId")).isEqualTo(3);
    }

    @Test
    void aRejectedSignupShowsTheFormAgainAndKeepsWhatWasTyped() throws Exception {
        when(authService.signUp("Alex", "a@b.com", "short", "short"))
                .thenThrow(new IllegalArgumentException("Your password needs at least 8 characters."));

        mockMvc.perform(post("/signup")
                        .param("displayName", "Alex").param("email", "a@b.com")
                        .param("password", "short").param("confirmPassword", "short"))
                .andExpect(view().name("signup"))
                .andExpect(model().attribute("error", "Your password needs at least 8 characters."))
                .andExpect(model().attribute("displayName", "Alex"))
                .andExpect(model().attribute("email", "a@b.com"));
    }

    // ---------- logout ----------

    @Test
    void logoutEndsTheSessionAndGoesHome() throws Exception {
        MvcResult result = mockMvc.perform(get("/logout").sessionAttr("userId", 3))
                .andExpect(redirectedUrl("/"))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    // ---------- one message per field ----------

    @Test
    void badSignupFieldsAreSentBackOneMessageEach() throws Exception {
        when(authService.signUp("Alex", "nope", "short", "short"))
                .thenThrow(new ValidationException(Map.of(
                        "email", "Enter a valid email address.",
                        "password", "Your password needs at least 8 characters.")));

        mockMvc.perform(post("/signup")
                        .param("displayName", "Alex").param("email", "nope")
                        .param("password", "short").param("confirmPassword", "short"))
                .andExpect(view().name("signup"))
                .andExpect(model().attribute("fieldErrors", Map.of(
                        "email", "Enter a valid email address.",
                        "password", "Your password needs at least 8 characters.")))
                .andExpect(model().attributeDoesNotExist("error"))
                .andExpect(model().attribute("displayName", "Alex"));
    }

    @Test
    void anEmptyLoginFormGetsAMessageUnderEachBoxAndNeverChecksTheDatabase() throws Exception {
        mockMvc.perform(post("/login").param("email", " ").param("password", ""))
                .andExpect(view().name("login"))
                .andExpect(model().attribute("fieldErrors", Map.of(
                        "email", "Enter your email address.",
                        "password", "Enter your password.")))
                .andExpect(model().attributeDoesNotExist("error"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void aLoginEmailWithoutAnAtSignIsRejected() throws Exception {
        mockMvc.perform(post("/login").param("email", "alex").param("password", "password1"))
                .andExpect(model().attribute("fieldErrors", Map.of("email", "Enter a valid email address.")))
                .andExpect(model().attribute("email", "alex"));

        verify(authService, never()).login(any(), any());
    }
}
