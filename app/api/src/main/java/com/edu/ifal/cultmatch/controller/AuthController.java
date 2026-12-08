package com.edu.ifal.cultmatch.controller;

import com.edu.ifal.cultmatch.dto.auth.AuthResponseDTO;
import com.edu.ifal.cultmatch.dto.auth.AuthUserResponseDTO;
import com.edu.ifal.cultmatch.dto.auth.LoginRequestDTO;
import com.edu.ifal.cultmatch.dto.auth.RegisterRequestDTO;
import com.edu.ifal.cultmatch.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDTO register(@Valid @RequestBody RegisterRequestDTO request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public AuthUserResponseDTO me() {
        return authService.me();
    }
}
