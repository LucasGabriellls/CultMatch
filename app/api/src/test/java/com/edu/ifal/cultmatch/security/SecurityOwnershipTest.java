package com.edu.ifal.cultmatch.security;

import com.edu.ifal.cultmatch.exception.ForbiddenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityOwnershipTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAllowMatchingProponentId() {
        AuthenticatedUser principal = mock(AuthenticatedUser.class);
        when(principal.getProponentId()).thenReturn(7L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        assertThatCode(() -> SecurityOwnership.requireProponent(7L)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectOtherProponentId() {
        AuthenticatedUser principal = mock(AuthenticatedUser.class);
        when(principal.getProponentId()).thenReturn(7L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        assertThatThrownBy(() -> SecurityOwnership.requireProponent(8L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Você não pode acessar dados de outro proponente.");
    }
}
