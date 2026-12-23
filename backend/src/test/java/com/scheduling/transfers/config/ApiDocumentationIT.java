package com.scheduling.transfers.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiDocumentationIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void opensTheDocumentationAtTheRoot() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui.html"));
    }

    @Test
    void usesHttpsWhenBehindTheHostingProxy() throws Exception {
        mockMvc.perform(get("/v3/api-docs")
                        .header("X-Forwarded-Proto", "https")
                        .header("X-Forwarded-Host", "api.example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servers[0].url").value("https://api.example.com"))
                .andExpect(jsonPath("$.paths['/api/transfers'].post").exists());
    }

    @Test
    void showsARealFieldNameInTheErrorExample() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.ApiError.properties.fields.example.sourceAccount")
                        .value("A conta de origem deve ter 10 dígitos"));
    }
}
