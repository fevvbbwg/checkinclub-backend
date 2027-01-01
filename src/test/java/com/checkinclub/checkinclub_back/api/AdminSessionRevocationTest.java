package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.global.security.CustomUserDetails;
import com.checkinclub.checkinclub_back.global.security.JwtAuthenticationFilter;
import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminSessionRevocationTest {
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tokenFromBeforeRevocationIsNotAuthenticated() throws Exception {
        var user = User.builder().username("admin").role("ROLE_ADMIN").adminSessionVersion(2).build();
        var principal = new CustomUserDetails(user);
        var jwt = mock(JwtTokenProvider.class);
        when(jwt.validateToken("previous-session")).thenReturn(true);
        when(jwt.getSessionVersion("previous-session")).thenReturn(1);
        when(jwt.getAuthentication("previous-session")).thenReturn(
                new UsernamePasswordAuthenticationToken(principal, "", principal.getAuthorities()));

        var request = new MockHttpServletRequest("GET", "/api/admin/users");
        request.addHeader("Authorization", "Bearer previous-session");
        new JwtAuthenticationFilter(jwt).doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void currentSessionVersionIsStillAuthenticated() throws Exception {
        var user = User.builder().username("admin").role("ROLE_ADMIN").adminSessionVersion(2).build();
        var principal = new CustomUserDetails(user);
        var jwt = mock(JwtTokenProvider.class);
        when(jwt.validateToken("current-session")).thenReturn(true);
        when(jwt.getSessionVersion("current-session")).thenReturn(2);
        when(jwt.getAuthentication("current-session")).thenReturn(
                new UsernamePasswordAuthenticationToken(principal, "", principal.getAuthorities()));

        var request = new MockHttpServletRequest("GET", "/api/admin/users");
        request.addHeader("Authorization", "Bearer current-session");
        new JwtAuthenticationFilter(jwt).doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
