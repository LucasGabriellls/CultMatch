package com.edu.ifal.cultmatch.security;

import com.edu.ifal.cultmatch.exception.ForbiddenException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityOwnership {

    private SecurityOwnership() {
    }

    public static void requireProponent(Long proponentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            return;
        }
        if (user.getProponentId() == null || !user.getProponentId().equals(proponentId)) {
            throw new ForbiddenException("Você não pode acessar dados de outro proponente.");
        }
    }
}
