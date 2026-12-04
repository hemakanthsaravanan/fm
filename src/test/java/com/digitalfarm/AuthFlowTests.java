package com.digitalfarm;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicPagesAccessibleAndProtectedPagesRedirectToLogin() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/home")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/css/home.css")).andExpect(status().isOk());
        mockMvc.perform(get("/js/home.js")).andExpect(status().isOk());

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/farmers"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/farm-map"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void registerLoginWithEmailAccessProtectedAndLogoutFlow() throws Exception {
        // 1. Register a new user with CSRF
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Ravi Sharma")
                        .param("username", "ravi_user")
                        .param("email", "ravi@farm.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        // 2. Duplicate username is rejected (stays on register view with 200)
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Another User")
                        .param("username", "ravi_user")
                        .param("email", "other@farm.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk());

        // 3. Login using email address + remember-me -> redirects to /dashboard
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "ravi@farm.com")
                        .param("password", "secret123")
                        .param("remember-me", "on"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        // 4. Authenticated session can access all 12 sidebar routes with the shared sidebar fragment
        String[] routes = {
                "/dashboard", "/farmers", "/farms", "/crops",
                "/activities", "/expenses", "/incomes", "/finance/summary",
                "/resources", "/harvests", "/reports", "/farm-map"
        };
        for (String route : routes) {
            mockMvc.perform(get(route).session(session)).andExpect(status().isOk());
        }

        // 5. Logout with CSRF -> redirects to /login?logout=true and invalidates session
        mockMvc.perform(post("/logout").with(csrf()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
