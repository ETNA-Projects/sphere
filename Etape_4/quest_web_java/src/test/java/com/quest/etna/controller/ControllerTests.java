package com.quest.etna;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ControllerTests {

    private static final String BEARER = "Authorization";

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    @Autowired
    UserRepository userRepo;

    private String userToken;
    private String adminToken;
    private Long victimId;
    private Long addressId;

    private String id(String prefix) {
        return prefix + System.nanoTime();
    }

    private String registerAndLogin(String username, String pwd, UserRole role) throws Exception {
        mvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("username", username, "password", pwd, "role", role.name()))))
                .andExpect(status().isCreated());

        if (role != UserRole.ROLE_USER) {
            User u = userRepo.findByUsername(username).orElseThrow();
            u.setRole(role);
            userRepo.save(u);
        }

        MvcResult auth = mvc.perform(post("/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("username", username, "password", pwd))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = mapper.readTree(auth.getResponse().getContentAsString());
        return body.get("token").asText();
    }

    private String json(Map<String, ?> map) throws Exception {
        return mapper.writeValueAsString(map);
    }

    @Test
    @Order(1)
    @DisplayName("/register, /authenticate et /me fonctionnent")
    @Transactional
    void testAuthenticate() throws Exception {
        String username = id("user_");
        String pwd = "pwd";

        mvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("username", username, "password", pwd))))
                .andExpect(status().isCreated());

        mvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("username", username, "password", pwd))))
                .andExpect(status().isConflict());

        MvcResult auth = mvc.perform(post("/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("username", username, "password", pwd))))
                .andExpect(status().isOk())
                .andReturn();

        userToken = mapper.readTree(auth.getResponse().getContentAsString()).get("token").asText();
        assertThat(userToken).isNotBlank();

        mvc.perform(get("/me").header(BEARER, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    @Order(2)
    @DisplayName("Routes /user : droits USER vs ADMIN")
    @Transactional
    void testUser() throws Exception {
        String uName = id("user_");
        String vName = id("victim_");
        String aName = id("admin_");

        userToken = registerAndLogin(uName, "u", UserRole.ROLE_USER);
        String victimToken = registerAndLogin(vName, "v", UserRole.ROLE_USER);
        adminToken = registerAndLogin(aName, "a", UserRole.ROLE_ADMIN);

        MvcResult vMe = mvc.perform(get("/me").header(BEARER, "Bearer " + victimToken)).andReturn();
        victimId = mapper.readTree(vMe.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(get("/user")).andExpect(status().isUnauthorized());

        mvc.perform(get("/user").header(BEARER, "Bearer " + userToken))
                .andExpect(status().isOk());

        mvc.perform(delete("/user/" + victimId).header(BEARER, "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/user/" + victimId).header(BEARER, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @Order(3)
    @DisplayName("Routes /address : droits USER vs ADMIN")
    @Transactional
    void testAddress() throws Exception {
        adminToken = registerAndLogin(id("admin_"), "a", UserRole.ROLE_ADMIN);
        userToken = registerAndLogin(id("user_"), "u", UserRole.ROLE_USER);

        mvc.perform(get("/address")).andExpect(status().isUnauthorized());

        mvc.perform(get("/address").header(BEARER, "Bearer " + adminToken))
                .andExpect(status().isOk());

        MvcResult add = mvc.perform(post("/address")
                .header(BEARER, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "street", "1 rue test",
                        "postalCode", "75000",
                        "city", "Paris",
                        "country", "France"))))
                .andExpect(status().isCreated())
                .andReturn();

        addressId = mapper.readTree(add.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(delete("/address/" + addressId).header(BEARER, "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/address/" + addressId).header(BEARER, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
