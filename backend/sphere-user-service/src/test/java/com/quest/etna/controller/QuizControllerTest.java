package com.quest.etna.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quest.etna.dto.QuizDto;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.service.QuizService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.mockito.Mockito;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class QuizControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuizService quizService;

    @TestConfiguration
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http.csrf().disable().authorizeHttpRequests().anyRequest().permitAll();
            return http.build();
        }
    }

    private User getMockUser() {
        User user = new User();
        user.setId(1);
        user.setUsername("testuser");
        user.setPassword("password");
        user.setRole(UserRole.ROLE_STUDENT);
        return user;
    }

    @Test
    void testGetAllQuizzes() throws Exception {
        QuizDto quiz = new QuizDto();
        quiz.setId(1);
        quiz.setTitle("Quiz 1");
        given(quizService.getAll(any(User.class))).willReturn(List.of(quiz));
        User user = getMockUser();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, user.getPassword(), user.getAuthorities());
        mockMvc.perform(get("/quiz").with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Quiz 1"));
    }

    @Test
    void testGetQuizById() throws Exception {
        QuizDto quiz = new QuizDto();
        quiz.setId(2);
        quiz.setTitle("Quiz 2");
        given(quizService.getById(eq(2), any(User.class))).willReturn(quiz);
        User user = getMockUser();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, user.getPassword(), user.getAuthorities());
        mockMvc.perform(get("/quiz/2").with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Quiz 2"));
    }

    @Test
    void testCreateQuiz() throws Exception {
        QuizDto quiz = new QuizDto();
        quiz.setTitle("New Quiz");
        QuizDto created = new QuizDto();
        created.setId(3);
        created.setTitle("New Quiz");
        given(quizService.create(any(QuizDto.class), any(User.class))).willReturn(created);
        User user = getMockUser();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, user.getPassword(), user.getAuthorities());
        mockMvc.perform(post("/quiz")
                .with(authentication(auth))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(quiz)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("New Quiz"));
    }

    @Test
    void testUpdateQuiz() throws Exception {
        QuizDto quiz = new QuizDto();
        quiz.setTitle("Updated Quiz");
        QuizDto updated = new QuizDto();
        updated.setId(4);
        updated.setTitle("Updated Quiz");
        given(quizService.update(eq(4), any(QuizDto.class), any(User.class))).willReturn(updated);
        User user = getMockUser();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, user.getPassword(), user.getAuthorities());
        mockMvc.perform(put("/quiz/4")
                .with(authentication(auth))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(quiz)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.title").value("Updated Quiz"));
    }

    @Test
    void testDeleteQuiz() throws Exception {
        User user = getMockUser();
        Authentication auth = new UsernamePasswordAuthenticationToken(user, user.getPassword(), user.getAuthorities());
        mockMvc.perform(delete("/quiz/5").with(authentication(auth)))
                .andExpect(status().isNoContent());
    }
} 