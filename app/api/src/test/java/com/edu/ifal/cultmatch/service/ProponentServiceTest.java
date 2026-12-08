package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.proponent.ProponentResponseDTO;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.exception.ForbiddenException;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.mapper.ProponentMapper;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import com.edu.ifal.cultmatch.security.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProponentServiceTest {

    @Mock
    private ProponentRepository proponentRepository;

    @Mock
    private ProponentMapper proponentMapper;

    private ProponentService proponentService;

    @BeforeEach
    void setUp() {
        proponentService = new ProponentService(proponentRepository, proponentMapper);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldFindExistingProponentById() {
        Proponent proponent = Proponent.create("Ana", LegalNature.PESSOA_FISICA, "12345678901",
                "AL", "Maceió", "Dança", 4, Set.of());
        ProponentResponseDTO response = new ProponentResponseDTO(7L, "Ana", LegalNature.PESSOA_FISICA,
                "12345678901", "AL", "Maceió", "Dança", 4, Set.of());

        when(proponentRepository.findById(7L)).thenReturn(Optional.of(proponent));
        when(proponentMapper.toResponseDTO(proponent)).thenReturn(response);

        assertThat(proponentService.findById(7L)).isEqualTo(response);
    }

    @Test
    void shouldRejectReadingAnotherProponentProfile() {
        AuthenticatedUser authenticatedUser = mock(AuthenticatedUser.class);
        when(authenticatedUser.getProponentId()).thenReturn(7L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(authenticatedUser, null));

        assertThatThrownBy(() -> proponentService.findById(8L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Você não pode acessar dados de outro proponente.");
    }

    @Test
    void shouldRejectMissingProponentId() {
        when(proponentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> proponentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Proponente não encontrado com id: 99");
    }
}
