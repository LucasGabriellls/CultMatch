package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.auth.LoginRequestDTO;
import com.edu.ifal.cultmatch.dto.auth.RegisterRequestDTO;
import com.edu.ifal.cultmatch.dto.proponent.ProponentRequestDTO;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.entity.User;
import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.enums.UserRole;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import com.edu.ifal.cultmatch.repository.UserRepository;
import com.edu.ifal.cultmatch.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private ProponentRepository proponentRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, proponentRepository,
                passwordEncoder, authenticationManager, jwtService);
    }

    @Test
    void shouldRegisterPropontentAndReturnAuthData() {
        var proponentRequest = new ProponentRequestDTO("Ana", LegalNature.PESSOA_FISICA,
                "12345678901", "AL", "Maceió", "Dança", 3, Set.of());
        var request = new RegisterRequestDTO(" ANA@EXAMPLE.COM ", "secret1", proponentRequest);

        when(passwordEncoder.encode("secret1")).thenReturn("encoded");
        when(proponentRepository.save(any(Proponent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        var response = authService.register(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("ana@example.com");
        assertThat(response.role()).isEqualTo(UserRole.PROPONENT);
    }

    @Test
    void shouldRejectInvalidLoginPassword() {
        var request = new LoginRequestDTO("ana@example.com", "wrong-password");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void shouldLoginAndReturnJwt() {
        Proponent proponent = Proponent.create("Ana", LegalNature.PESSOA_FISICA,
                "12345678901", "AL", "Maceió", "Dança", 3, Set.of());
        User user = new User("ana@example.com", "encoded", UserRole.PROPONENT, proponent);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(userRepository.findByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        var response = authService.login(new LoginRequestDTO("ana@example.com", "secret1"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.role()).isEqualTo(UserRole.PROPONENT);
    }
}
