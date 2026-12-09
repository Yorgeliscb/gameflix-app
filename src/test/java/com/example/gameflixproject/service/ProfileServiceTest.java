package com.example.gameflixproject.service;

import com.example.gameflixproject.dto.ProfileRequest;
import com.example.gameflixproject.entity.*;
import com.example.gameflixproject.repository.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileServiceTest {
    ProfileRepository profiles;
    UserRepository users;
    ProfileService service;
    Profile profile;

    @BeforeEach
    void setup() {
        profiles = mock(ProfileRepository.class);
        users = mock(UserRepository.class);
        service = new ProfileService(profiles, users);
        User user = new User(); user.setId(1L);
        profile = new Profile(); profile.setId(3L); profile.setUser(user);
        profile.setName("Alex"); profile.setAvatar("ROBOT");
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(profiles.findByIdAndUserId(3L, 1L)).thenReturn(Optional.of(profile));
        when(profiles.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void create_ShouldBelongToAuthenticatedAccountAndTrimName() {
        var result = service.create(1L, new ProfileRequest(" Alex ", "FOX"));
        assertEquals("Alex", result.name());
        assertEquals("FOX", result.avatar());
        var captor = org.mockito.ArgumentCaptor.forClass(Profile.class);
        verify(profiles).save(captor.capture());
        assertEquals(1L, captor.getValue().getUser().getId());
    }

    @Test
    void list_ShouldReturnOnlyCurrentAccountsProfiles() {
        when(profiles.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(profile));
        assertEquals("Alex", service.list(1L).getFirst().name());
        verify(profiles).findByUserIdOrderByIdAsc(1L);
    }

    @Test
    void select_ShouldReturnOwnedProfile() {
        assertEquals(3L, service.select(1L, 3L).id());
    }

    @Test
    void anotherAccount_ShouldNotSelectEditOrDeleteProfile() {
        when(profiles.findByIdAndUserId(3L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.select(2L, 3L));
        assertThrows(ResponseStatusException.class,
                () -> service.update(2L, 3L, new ProfileRequest("Intruder", "ALIEN")));
        assertThrows(ResponseStatusException.class, () -> service.delete(2L, 3L));
        verify(profiles, never()).save(any());
        verify(profiles, never()).delete(any());
    }

    @Test
    void updateAndDelete_ShouldWorkForOwner() {
        assertEquals("Rivera", service.update(1L, 3L, new ProfileRequest("Rivera", "STAR")).name());
        service.delete(1L, 3L);
        verify(profiles).delete(profile);
    }
}
