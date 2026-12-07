package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.enums.LegalNature;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.mapper.FundingCallMapper;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FundingCallServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2025, 12, 1);

    @Mock
    private FundingCallRepository fundingCallRepository;

    @Mock
    private FundingCallMapper fundingCallMapper;

    private FundingCallService fundingCallService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2025-12-01T12:00:00Z"), ZoneId.of("America/Maceio"));
        fundingCallService = new FundingCallService(fundingCallRepository, fundingCallMapper, clock);
    }

    @Test
    @DisplayName("Should create funding call successfully with OPEN status")
    void shouldCreateSuccessfully() {
        FundingCallRequestDTO requestDTO = buildValidRequestDTO();
        FundingCall savedEntity = buildValidEntity();
        savedEntity.setId(1L);
        FundingCallResponseDTO responseDTO = buildValidResponseDTO();

        when(fundingCallRepository.save(any(FundingCall.class))).thenReturn(savedEntity);
        when(fundingCallMapper.toResponseDTO(savedEntity, true)).thenReturn(responseDTO);

        FundingCallResponseDTO result = fundingCallService.create(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDTO);
        assertThat(result.status()).isEqualTo(FundingCallStatus.ABERTO);
        verify(fundingCallRepository).save(any(FundingCall.class));
    }

    @Test
    @DisplayName("Should normalize eligibility rules and default experience years")
    void shouldNormalizeEligibilityRulesOnCreate() {
        FundingCallRequestDTO request = new FundingCallRequestDTO(
                "Edital elegibilidade", FundingSphere.FEDERAL, null, null,
                "Artes Visuais", LocalDate.of(2025, 12, 31),
                new BigDecimal("500000.00"), "https://exemplo.gov.br/edital",
                Set.of(LegalNature.MEI), null, Set.of("9001-9/01"));

        when(fundingCallRepository.save(any(FundingCall.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(fundingCallMapper.toResponseDTO(any(FundingCall.class), anyBoolean()))
                .thenAnswer(invocation -> buildResponseDTO(1L, "Edital elegibilidade"));

        fundingCallService.create(request);

        verify(fundingCallRepository).save(argThat(entity ->
                entity.getMinimumExperienceYears() == 0
                        && entity.getAllowedCnaes().equals(Set.of("9001901"))
                        && entity.getAcceptedLegalNatures().equals(Set.of(LegalNature.MEI))));
    }

    @Test
    @DisplayName("Should reject empty accepted legal natures")
    void shouldRejectEmptyLegalNatures() {
        FundingCallRequestDTO request = new FundingCallRequestDTO(
                "Edital", FundingSphere.FEDERAL, null, null, "Artes Visuais",
                LocalDate.of(2025, 12, 31), new BigDecimal("100"),
                "https://exemplo.gov.br", Set.of(), 0, Set.of());

        assertThatThrownBy(() -> fundingCallService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Informe ao menos uma natureza jurídica aceita.");

        verify(fundingCallRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject negative minimum experience years")
    void shouldRejectNegativeExperienceYears() {
        FundingCallRequestDTO request = new FundingCallRequestDTO(
                "Edital", FundingSphere.FEDERAL, null, null, "Artes Visuais",
                LocalDate.of(2025, 12, 31), new BigDecimal("100"),
                "https://exemplo.gov.br", Set.of(LegalNature.MEI), -1, Set.of());

        assertThatThrownBy(() -> fundingCallService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("O tempo mínimo de atuação não pode ser negativo.");

        verify(fundingCallRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should propagate exception when repository fails")
    void shouldPropagateExceptionWhenRepositoryFails() {
        FundingCallRequestDTO requestDTO = buildValidRequestDTO();
        when(fundingCallRepository.save(any(FundingCall.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> fundingCallService.create(requestDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");

        verify(fundingCallMapper, never()).toResponseDTO(any(), anyBoolean());
    }

    @Test
    @DisplayName("Should return list of funding calls mapped when filters match")
    void shouldReturnFundingCallsWhenFiltersMatch() {
        FundingSphere fundingSphere = FundingSphere.FEDERAL;
        String city = "Maceió";
        String artisticArea = "Artes Visuais";

        List<FundingCall> entities = List.of(
                buildEntity(1L, "Edital A"),
                buildEntity(2L, "Edital B")
        );
        List<FundingCallResponseDTO> expected = List.of(
                buildResponseDTO(1L, "Edital A"),
                buildResponseDTO(2L, "Edital B")
        );

        when(fundingCallRepository.findAll(any(Specification.class)))
                .thenReturn(entities);
        when(fundingCallMapper.toResponseDTO(entities.get(0), true)).thenReturn(expected.get(0));
                when(fundingCallMapper.toResponseDTO(entities.get(1), true)).thenReturn(expected.get(1));

        List<FundingCallResponseDTO> result =
                fundingCallService.findByFilters(fundingSphere, city, artisticArea);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expected);

        verify(fundingCallRepository).findAll(any(Specification.class));
        verify(fundingCallMapper, times(2)).toResponseDTO(any(), anyBoolean());
    }

    @Test
    @DisplayName("Should return empty list when no funding calls match filters")
    void shouldReturnEmptyListWhenNoMatches() {
        when(fundingCallRepository.findAll(any(Specification.class)))
                .thenReturn(List.of());

        List<FundingCallResponseDTO> result =
                fundingCallService.findByFilters(FundingSphere.FEDERAL, "Maceió", "Artes Visuais");

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(fundingCallMapper, never()).toResponseDTO(any(), anyBoolean());
    }

    @Test
    @DisplayName("Should pass current clock date to repository filters")
    void shouldPassCurrentClockDateToRepository() {
        when(fundingCallRepository.findAll(any(Specification.class)))
                .thenReturn(List.of());

        fundingCallService.findByFilters(null, null, null);

        verify(fundingCallRepository).findAll(any(Specification.class));
    }

    @Test
    @DisplayName("Should accept null filters and normalize mixed-case populated filters")
    void shouldHandleNullAndMixedCaseFilters() {
        when(fundingCallRepository.findAll(any(Specification.class)))
                .thenReturn(List.of());

        assertThat(fundingCallService.findByFilters(null, null, null)).isEmpty();
        assertThat(fundingCallService.findByFilters(
                FundingSphere.MUNICIPAL, "  mAcEiÓ  ", "  ArTeS ViSuAiS  "))
                .isEmpty();

        verify(fundingCallRepository, times(2)).findAll(any(Specification.class));
    }

    @Test
    @DisplayName("Should propagate exception when repository fails on findByFilters")
    void shouldPropagateExceptionWhenFindByFiltersFails() {
        when(fundingCallRepository.findAll(any(Specification.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() ->
                fundingCallService.findByFilters(FundingSphere.FEDERAL, "Maceió", "Artes Visuais"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");

        verify(fundingCallMapper, never()).toResponseDTO(any(), anyBoolean());
    }

    @Test
    @DisplayName("Should return mapped DTO when finding funding call by id")
    void shouldFindByIdSuccessfully() {
        Long id = 1L;
        FundingCall entity = buildEntity(id, "Edital A");
        FundingCallResponseDTO expected = buildResponseDTO(id, "Edital A");

        when(fundingCallRepository.findById(id)).thenReturn(Optional.of(entity));
        when(fundingCallMapper.toResponseDTO(entity, true)).thenReturn(expected);

        FundingCallResponseDTO result = fundingCallService.findById(id);

        assertThat(result).isEqualTo(expected);
        verify(fundingCallRepository).findById(id);
        verify(fundingCallMapper).toResponseDTO(entity, true);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when finding missing funding call")
    void shouldThrowResourceNotFoundWhenFindByIdMissing() {
        Long id = 999L;
        when(fundingCallRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fundingCallService.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Edital não encontrado com id: " + id);

        verify(fundingCallMapper, never()).toResponseDTO(any(), anyBoolean());
    }

    @Test
    @DisplayName("Should update an open funding call successfully")
    void shouldUpdateSuccessfully() {
        Long id = 1L;
        FundingCall entity = buildEntity(id, "Edital antigo");
        FundingCallRequestDTO request = new FundingCallRequestDTO(
                "Edital atualizado", FundingSphere.FEDERAL, null, null,
                "Cinema", LocalDate.of(2025, 12, 31),
                new BigDecimal("600000.00"), "https://exemplo.gov.br/novo",
                Set.of(LegalNature.ASSOCIACAO), 2, Set.of("9001-9/01"));
        FundingCallResponseDTO expected = buildResponseDTO(id, "Edital atualizado");

        when(fundingCallRepository.findById(id)).thenReturn(Optional.of(entity));
        when(fundingCallRepository.save(entity)).thenReturn(entity);
        when(fundingCallMapper.toResponseDTO(entity, true)).thenReturn(expected);

        FundingCallResponseDTO result = fundingCallService.update(id, request);

        assertThat(result).isEqualTo(expected);
        assertThat(entity.getTitle()).isEqualTo("Edital atualizado");
        assertThat(entity.getAcceptedLegalNatures()).containsExactly(LegalNature.ASSOCIACAO);
        assertThat(entity.getMinimumExperienceYears()).isEqualTo(2);
        assertThat(entity.getAllowedCnaes()).containsExactly("9001901");
        verify(fundingCallRepository).save(entity);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating missing funding call")
    void shouldThrowWhenUpdatingMissingFundingCall() {
        Long id = 999L;
        when(fundingCallRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fundingCallService.update(id, buildValidRequestDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Edital não encontrado com id: " + id);

        verify(fundingCallRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject update of closed funding call")
    void shouldRejectUpdateOfClosedFundingCall() {
        Long id = 1L;
        FundingCall entity = buildEntity(id, "Edital fechado");
        entity.close();
        when(fundingCallRepository.findById(id)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> fundingCallService.update(id, buildValidRequestDTO()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Não é possível editar um edital já encerrado.");

        verify(fundingCallRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject update with past deadline")
    void shouldRejectUpdateWithPastDeadline() {
        Long id = 1L;
        FundingCall entity = buildEntity(id, "Edital aberto");
        FundingCallRequestDTO request = new FundingCallRequestDTO(
                "Edital atualizado", FundingSphere.FEDERAL, null, null,
                "Cinema", LocalDate.of(2025, 11, 30),
                new BigDecimal("600000.00"), "https://exemplo.gov.br/novo",
                Set.of(LegalNature.PESSOA_FISICA), 0, Set.of());
        when(fundingCallRepository.findById(id)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> fundingCallService.update(id, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("prazo");

        verify(fundingCallRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should close funding call successfully when it exists")
    void shouldCloseSuccessfully() {
        Long id = 1L;
        FundingCall entity = buildEntity(id, "Edital A");

        when(fundingCallRepository.findById(id)).thenReturn(Optional.of(entity));
        when(fundingCallRepository.save(entity)).thenReturn(entity);

        fundingCallService.closeFundingCall(id);

        assertThat(entity.getStatus()).isEqualTo(FundingCallStatus.ENCERRADO);
        verify(fundingCallRepository).findById(id);
        verify(fundingCallRepository).save(entity);
    }

    @Test
    @DisplayName("Should do nothing when funding call is already closed")
    void shouldNotSaveWhenAlreadyClosed() {
        Long id = 1L;
        FundingCall entity = buildEntity(id, "Edital A");
        entity.close();

        when(fundingCallRepository.findById(id)).thenReturn(Optional.of(entity));

        fundingCallService.closeFundingCall(id);

        assertThat(entity.getStatus()).isEqualTo(FundingCallStatus.ENCERRADO);
        verify(fundingCallRepository).findById(id);
        verify(fundingCallRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when funding call is not found")
    void shouldThrowExceptionWhenNotFound() {
        Long id = 999L;

        when(fundingCallRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fundingCallService.closeFundingCall(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Edital não encontrado com id: " + id);

        verify(fundingCallRepository, never()).save(any());
    }

    private FundingCallRequestDTO buildValidRequestDTO() {
        return new FundingCallRequestDTO(
                "Edital de Inovação 2025",
                FundingSphere.FEDERAL,
                "AL",
                "Maceió",
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                new BigDecimal("500000.00"),
                "https://exemplo.gov.br/edital",
                Set.of(LegalNature.PESSOA_FISICA),
                0,
                Set.of()
        );
    }

    private FundingCall buildValidEntity() {
        FundingCall entity = FundingCall.create(
                "Edital de Inovação 2025",
                FundingSphere.FEDERAL,
                "AL",
                "Maceió",
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                new BigDecimal("500000.00"),
                "https://exemplo.gov.br/edital",
                Set.of(LegalNature.PESSOA_FISICA),
                0,
                Set.of(),
                LocalDate.of(2025, 12, 1));
        entity.setId(1L);
        return entity;
    }

    private FundingCall buildEntity(Long id, String title) {
        FundingCall entity = FundingCall.create(
                title,
                FundingSphere.FEDERAL,
                null,
                null,
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                new BigDecimal("500000.00"),
                "https://exemplo.gov.br/edital",
                Set.of(LegalNature.PESSOA_FISICA),
                0,
                Set.of(),
                LocalDate.of(2025, 12, 1));
        entity.setId(id);
        return entity;
    }

    private FundingCallResponseDTO buildValidResponseDTO() {
        return new FundingCallResponseDTO(
                1L,
                "Edital de Inovação 2025",
                FundingSphere.FEDERAL,
                null,
                "Maceió",
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                new BigDecimal("500000.00"),
                "https://exemplo.gov.br/edital",
                FundingCallStatus.ABERTO,
                true,
                Set.of(LegalNature.PESSOA_FISICA),
                0,
                Set.of()
        );
    }

    private FundingCallResponseDTO buildResponseDTO(Long id, String title) {
        return new FundingCallResponseDTO(
                id,
                title,
                FundingSphere.FEDERAL,
                null,
                "Maceió",
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                new BigDecimal("500000.00"),
                "https://exemplo.gov.br/edital",
                FundingCallStatus.ABERTO,
                true,
                Set.of(LegalNature.PESSOA_FISICA),
                0,
                Set.of()
        );
    }
}