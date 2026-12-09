package com.example.gameflixproject.service;

import com.example.gameflixproject.config.*;
import com.example.gameflixproject.controller.*;
import com.example.gameflixproject.entity.User;
import com.example.gameflixproject.repository.UserRepository;
import jakarta.servlet.Filter;
import java.util.Optional;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitWebConfig(AccountApiTest.Config.class)
class AccountApiTest {
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, UserController.class, AccountService.class, ProfileController.class, ProfileService.class, GameController.class, GameService.class,
            PasswordConfig.class, ApiErrorHandler.class})
    static class Config {
        @Bean UserRepository users() { return mock(UserRepository.class); }
        @Bean com.example.gameflixproject.repository.GameRepository games() { return mock(com.example.gameflixproject.repository.GameRepository.class); }
        @Bean com.example.gameflixproject.repository.GenreRepository genres() { return mock(com.example.gameflixproject.repository.GenreRepository.class); }
        @Bean com.example.gameflixproject.repository.ProfileRepository profiles() {
            return mock(com.example.gameflixproject.repository.ProfileRepository.class);
        }
        @Bean JwtEncoder encoder() { return new JwtConfig().jwtEncoder(key()); }
        @Bean JwtDecoder decoder(UserRepository users) {
            return new JwtConfig().jwtDecoder(key(), users, "gameflix-api");
        }
        private SecretKeySpec key() { return new SecretKeySpec(new byte[32], "HmacSHA256"); }
    }

    @Autowired WebApplicationContext context;
    @Autowired UserRepository users;
    @Autowired com.example.gameflixproject.repository.GameRepository games;
    @Autowired com.example.gameflixproject.repository.GenreRepository genres;
    @Autowired com.example.gameflixproject.repository.ProfileRepository profiles;
    @Autowired PasswordEncoder passwords;
    @Autowired JwtEncoder encoder;
    MockMvc mvc;
    String token;
    User user;

    @BeforeEach
    void setup() {
        reset(users);
        reset(games, genres);
        reset(profiles);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
        user = new User();
        user.setId(1L);
        user.setEmail("alex@example.com");
        user.setPassword(passwords.encode("Original123!"));
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(users.findLockedById(1L)).thenReturn(Optional.of(user));
        when(users.save(user)).thenReturn(user);
        token = new JwtService(encoder, "gameflix-api", 60).createToken(user);
    }

    @Test
    void catalog_ShouldRequireLoginAndAnOwnedProfile() throws Exception {
        mvc.perform(get("/api/profiles/3/catalog")).andExpect(status().isUnauthorized());
        when(profiles.findByIdAndUserId(3L, 1L)).thenReturn(Optional.empty());
        mvc.perform(get("/api/profiles/3/catalog").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        verifyNoInteractions(games);
    }

    @Test
    void catalog_ShouldBrowseAndReturn404ForMissingGame() throws Exception {
        var profile = new com.example.gameflixproject.entity.Profile(); profile.setId(3L);
        when(profiles.findByIdAndUserId(3L,1L)).thenReturn(Optional.of(profile));
        when(games.search(eq(""), isNull(), any())).thenReturn(org.springframework.data.domain.Page.empty());
        mvc.perform(get("/api/profiles/3/catalog").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.games").isEmpty());
        mvc.perform(get("/api/profiles/3/catalog/99").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/profiles/3/catalog?page=-1").header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void profiles_ShouldRequireLoginAndValidateNameAndAvatar() throws Exception {
        mvc.perform(get("/api/profiles")).andExpect(status().isUnauthorized());
        when(profiles.findByUserIdOrderByIdAsc(1L)).thenReturn(java.util.List.of());
        mvc.perform(get("/api/profiles").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(post("/api/profiles").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"name\":\" \",\"avatar\":\"ROBOT\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/profiles").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"name\":\"Alex\",\"avatar\":\"bad\"}"))
                .andExpect(status().isBadRequest());
        when(profiles.save(any())).thenAnswer(invocation -> {
            com.example.gameflixproject.entity.Profile profile = invocation.getArgument(0);
            profile.setId(4L); return profile;
        });
        mvc.perform(post("/api/profiles").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"name\":\"Alex\",\"avatar\":\"ROBOT\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Alex"));
    }

    @Test
    void profiles_ShouldRejectAccessToAnotherAccountsProfile() throws Exception {
        when(profiles.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());
        mvc.perform(post("/api/profiles/99/select").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/profiles/99").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"name\":\"Alex\",\"avatar\":\"ROBOT\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/profiles/99").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        verify(profiles, never()).save(any());
        verify(profiles, never()).delete(any());
    }

    @Test
    void theme_ShouldRequireLoginValidateChoiceAndPersistPreference() throws Exception {
        mvc.perform(put("/api/users/me/preferences").contentType("application/json")
                .content("{\"theme\":\"dark\"}")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/users/me/preferences").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"theme\":\"blue\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/users/me/preferences").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/users/me/preferences").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"theme\":\"dark\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.theme").value("dark"));
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.theme").value("dark"));
    }

    @Test
    void account_ShouldRequireAuthentication() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/users/me").contentType("application/json")
                .content("{\"firstName\":\"Alex\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void account_ShouldUpdateNamesAndRejectOversizedFields() throws Exception {
        mvc.perform(put("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"firstName\":\"Alex\",\"lastName\":\"Rivera\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Alex"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(put("/api/users/me").header("Authorization", "Bearer " + token)
                .contentType("application/json").content("{\"firstName\":\"" + "a".repeat(101) + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void passwordChange_ShouldRejectShortPasswordThenRevokeOldTokenOnSuccess() throws Exception {
        mvc.perform(post("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .content("{\"currentPassword\":\"Original123!\",\"newPassword\":\"short\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/users/me/password").header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .content("{\"currentPassword\":\"Original123!\",\"newPassword\":\"Replacement123!\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_ShouldRevokeTokenAtSecurityFilter() throws Exception {
        mvc.perform(post("/api/users/me/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }
}
