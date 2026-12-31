package com.skillgaptwin.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StaticResourcesAndErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/",
            "/index.html",
            "/pages/login.html",
            "/favicon.ico",
            "/css/variables.css",
            "/css/common.css",
            "/css/auth.css",
            "/css/dashboard.css",
            "/css/skills.css",
            "/css/responsive.css",
            "/js/config.js",
            "/js/api.js",
            "/js/landing.js",
            "/js/auth.js",
            "/js/auth-guard.js"
    })
    void publicStaticResourcesReturnOk(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk());
    }

    @Test
    void missingStaticResourceReturns404WithoutLeakingInternalPath() throws Exception {
        mockMvc.perform(get("/css/does-not-exist-internal.css"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Resource not found"))
                .andExpect(content().string(not(containsString("does-not-exist-internal.css"))))
                .andExpect(content().string(not(containsString("Exception"))));
    }

    @Test
    void protectedEndpointStillRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/student/profile"))
                .andExpect(status().isUnauthorized());
    }
}
