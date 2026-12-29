package com.checkinclub.checkinclub_back.global.init;

import com.checkinclub.checkinclub_back.domain.personal.profile.repository.ProfileRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminBootstrapInitializerTest {
    @Test
    void existingNonAdminIsNeverPromotedByBootstrap() {
        var users = mock(UserRepository.class);
        var profiles = mock(ProfileRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var initializer = new AdminBootstrapInitializer(users, profiles, encoder);
        ReflectionTestUtils.setField(initializer, "username", "admin");
        ReflectionTestUtils.setField(initializer, "password", "test-only-password");
        User user = User.builder().username("admin").role("ROLE_USER").build();
        when(users.findByUsername("admin")).thenReturn(Optional.of(user));

        assertThrows(IllegalStateException.class, () -> initializer.run(null));
        assertEquals("ROLE_USER", user.getRole());
        verify(users, never()).save(any());
        verifyNoInteractions(profiles, encoder);
    }
}
