package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.auth.AuthResponseDTO;
import com.edu.ifal.cultmatch.dto.auth.AuthUserResponseDTO;
import com.edu.ifal.cultmatch.dto.auth.LoginRequestDTO;
import com.edu.ifal.cultmatch.dto.auth.RegisterRequestDTO;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.entity.User;
import com.edu.ifal.cultmatch.enums.UserRole;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import com.edu.ifal.cultmatch.repository.UserRepository;
import com.edu.ifal.cultmatch.security.AuthenticatedUser;
import com.edu.ifal.cultmatch.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ProponentRepository proponentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       ProponentRepository proponentRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.proponentRepository = proponentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("Já existe um usuário cadastrado com este e-mail.");
        }

        var proponentRequest = request.proponent();
        Proponent proponent = Proponent.create(
                proponentRequest.name(), proponentRequest.legalNature(), proponentRequest.document(),
                proponentRequest.state(), proponentRequest.city(), proponentRequest.artisticArea(),
                proponentRequest.experienceYears(), proponentRequest.cnaes());

        if (proponentRepository.existsByDocument(proponent.getDocument())) {
            throw new BusinessRuleException("Já existe um proponente cadastrado com este documento.");
        }

        Proponent savedProponent = proponentRepository.save(proponent);
        User user = new User(email, passwordEncoder.encode(request.password()), UserRole.PROPONENT, savedProponent);
        User savedUser = userRepository.save(user);

        return toAuthResponse(savedUser, jwtService.generateToken(savedUser));
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessRuleException("Usuário não encontrado."));
        return toAuthResponse(user, jwtService.generateToken(user));
    }

    public AuthUserResponseDTO me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser authenticatedUser)) {
            throw new BusinessRuleException("Usuário não autenticado.");
        }
        User user = userRepository.findById(authenticatedUser.getUserId())
                .orElseThrow(() -> new BusinessRuleException("Usuário não encontrado."));
        Long proponentId = user.getProponent() == null ? null : user.getProponent().getId();
        return new AuthUserResponseDTO(user.getId(), user.getEmail(), user.getRole(), proponentId);
    }

    private AuthResponseDTO toAuthResponse(User user, String token) {
        Long proponentId = user.getProponent() == null ? null : user.getProponent().getId();
        return new AuthResponseDTO(token, user.getId(), user.getEmail(), user.getRole(), proponentId);
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
