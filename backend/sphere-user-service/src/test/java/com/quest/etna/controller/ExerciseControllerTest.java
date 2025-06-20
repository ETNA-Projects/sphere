package com.quest.etna.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.quest.etna.service.ExerciseService;
import com.quest.etna.client.StorageClient;
import com.quest.etna.client.IAServiceClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import com.quest.etna.config.SecurityConfig;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.context.annotation.Bean;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ExerciseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExerciseService exerciseService;

    @MockBean
    private StorageClient storageClient;

    @MockBean
    private IAServiceClient iaServiceClient;

    @Test
    public void testGenerateExercisePdf() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", "dummy content".getBytes()
        );

        // Simule un PDF généré non vide
        byte[] fakePdf = "PDF".getBytes();
        given(iaServiceClient.generateExercisePdf(any(MockMultipartFile.class), any(String.class))).willReturn(fakePdf);

        mockMvc.perform(multipart("/exercise/generate")
                .file(file)
                .param("lang", "fr")
                .header("x-access-token", "dummy-token"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/pdf"))
            .andExpect(header().string("Content-Disposition", "attachment; filename=exercises.pdf"))
            .andExpect(result -> {
                byte[] pdfBytes = result.getResponse().getContentAsByteArray();
                assertTrue(pdfBytes.length > 0, "Le PDF généré ne doit pas être vide");
            });
    }

    @TestConfiguration
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http.csrf().disable()
                .authorizeHttpRequests().anyRequest().permitAll();
            return http.build();
        }
    }
} 