package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.proponent.ProponentRequestDTO;
import com.edu.ifal.cultmatch.dto.proponent.ProponentResponseDTO;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import com.edu.ifal.cultmatch.exception.ForbiddenException;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.mapper.ProponentMapper;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import com.edu.ifal.cultmatch.security.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
    void shouldCreatePessoaFisicaWithNormalizedDocument() {
        ProponentRequestDTO request = new ProponentRequestDTO(
                "Maria Silva", LegalNature.PESSOA_FISICA, "123.456.789-01",
                " al ", "Maceió", "Música", 3, Set.of());

        when(proponentRepository.save(any(Proponent.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(proponentMapper.toResponseDTO(any(Proponent.class))).thenAnswer(invocation -> {
            Proponent p = invocation.getArgument(0);
            return new ProponentResponseDTO(1L, p.getName(), p.getLegalNature(), p.getDocument(),
                    p.getState(), p.getCity(), p.getArtisticArea(), p.getExperienceYears(), p.getCnaes());
        });

        ProponentResponseDTO response = proponentService.create(request);

        assertThat(response.document()).isEqualTo("12345678901");
        assertThat(response.state()).isEqualTo("AL");
        verify(proponentRepository).existsByDocument("12345678901");
    }

    @Test
    void shouldCreateMeiWithNormalizedCnpjAndCnaes() {
        ProponentRequestDTO request = new ProponentRequestDTO(
                "Estúdio Cultura", LegalNature.MEI, "12.345.678/0001-90",
                "se", "Aracaju", "Artes Visuais", 2,
                Set.of("9001-9/01", " 9002-8 "));

        when(proponentRepository.save(any(Proponent.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(proponentMapper.toResponseDTO(any(Proponent.class))).thenAnswer(invocation -> {
            Proponent p = invocation.getArgument(0);
            return new ProponentResponseDTO(2L, p.getName(), p.getLegalNature(), p.getDocument(),
                    p.getState(), p.getCity(), p.getArtisticArea(), p.getExperienceYears(), p.getCnaes());
        });

        ProponentResponseDTO response = proponentService.create(request);

        assertThat(response.document()).isEqualTo("12345678000190");
        assertThat(response.cnaes()).containsExactlyInAnyOrder("9001901", "90028");
    }

    @Test
    void shouldCreateAssociacaoWithNormalizedCnpjAndCnaes() {
        ProponentRequestDTO request = new ProponentRequestDTO(
                "Coletivo Cultural", LegalNature.ASSOCIACAO, "98.765.432/0001-10",
                "BA", "Salvador", "Teatro", 5, Set.of("90.01-9/01"));

        when(proponentRepository.save(any(Proponent.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(proponentMapper.toResponseDTO(any(Proponent.class))).thenAnswer(invocation -> {
            Proponent p = invocation.getArgument(0);
            return new ProponentResponseDTO(3L, p.getName(), p.getLegalNature(), p.getDocument(),
                    p.getState(), p.getCity(), p.getArtisticArea(), p.getExperienceYears(), p.getCnaes());
        });

        ProponentResponseDTO response = proponentService.create(request);

        assertThat(response.document()).isEqualTo("98765432000110");
        assertThat(response.cnaes()).containsExactly("9001901");
    }

    @Test
    void shouldRejectDuplicateDocumentWithoutSaving() {
        ProponentRequestDTO request = new ProponentRequestDTO(
                "Maria", LegalNature.PESSOA_FISICA, "123.456.789-01",
                "AL", "Maceió", "Música", 0, Set.of());

        when(proponentRepository.existsByDocument("12345678901")).thenReturn(true);

        assertThatThrownBy(() -> proponentService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Já existe um proponente cadastrado com este documento.");
        verify(proponentRepository, never()).save(any(Proponent.class));
    }

    @Test
    void shouldRejectInvalidPessoaFisicaCpf() {
        ProponentRequestDTO request = new ProponentRequestDTO(
                "João", LegalNature.PESSOA_FISICA, "123.456",
                "AL", "Maceió", "Música", 0, Set.of());

        assertThatThrownBy(() -> proponentService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("CPF inválido para a natureza jurídica.");
    }

    @Test
    void shouldRejectMeiWithoutCnae() {
        ProponentRequestDTO request = new ProponentRequestDTO(
                "João MEI", LegalNature.MEI, "12.345.678/0001-90",
                "AL", "Maceió", "Música", 0, Set.of());

        assertThatThrownBy(() -> proponentService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Informe ao menos um CNAE para MEI ou Associação.");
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
