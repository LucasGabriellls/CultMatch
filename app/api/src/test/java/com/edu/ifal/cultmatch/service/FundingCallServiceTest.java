package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.mapper.FundingCallMapper;
import com.edu.ifal.cultmatch.repository.FundingCallRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FundingCallServiceTest {

    @Mock
    private FundingCallRepository fundingCallRepository;

    @Mock
    private FundingCallMapper fundingCallMapper;

    @InjectMocks
    private FundingCallService fundingCallService;

    @Test
    @DisplayName("Should create funding call successfully with OPEN status")
    void shouldCreateSuccessfully() {
        FundingCallRequestDTO requestDTO = buildValidRequestDTO();
        FundingCall entity = buildValidEntity();
        FundingCall savedEntity = buildSavedEntity();
        FundingCallResponseDTO responseDTO = buildValidResponseDTO();

        when(fundingCallMapper.toEntity(requestDTO)).thenReturn(entity);
        when(fundingCallRepository.save(entity)).thenReturn(savedEntity);
        when(fundingCallMapper.toResponseDTO(savedEntity)).thenReturn(responseDTO);

        FundingCallResponseDTO result = fundingCallService.create(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDTO);
        assertThat(result.status()).isEqualTo(FundingCallStatus.ABERTO);
        verify(fundingCallRepository).save(entity);
    }

    @Test
    @DisplayName("Should propagate exception when repository fails")
    void shouldPropagateExceptionWhenRepositoryFails() {
        FundingCallRequestDTO requestDTO = buildValidRequestDTO();
        FundingCall entity = buildValidEntity();

        when(fundingCallMapper.toEntity(requestDTO)).thenReturn(entity);
        when(fundingCallRepository.save(entity))
                .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> fundingCallService.create(requestDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");

        verify(fundingCallMapper, never()).toResponseDTO(any());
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

        when(fundingCallRepository.findByFilters(
                fundingSphere, city, artisticArea, FundingCallStatus.ABERTO))
                .thenReturn(entities);
        when(fundingCallMapper.toResponseDTO(entities.get(0))).thenReturn(expected.get(0));
        when(fundingCallMapper.toResponseDTO(entities.get(1))).thenReturn(expected.get(1));

        List<FundingCallResponseDTO> result =
                fundingCallService.findByFilters(fundingSphere, city, artisticArea);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expected);

        verify(fundingCallRepository)
                .findByFilters(fundingSphere, city, artisticArea, FundingCallStatus.ABERTO);
        verify(fundingCallMapper, times(2)).toResponseDTO(any());
    }

    @Test
    @DisplayName("Should return empty list when no funding calls match filters")
    void shouldReturnEmptyListWhenNoMatches() {
        when(fundingCallRepository.findByFilters(any(), any(), any(), any()))
                .thenReturn(List.of());

        List<FundingCallResponseDTO> result =
                fundingCallService.findByFilters(FundingSphere.FEDERAL, "Maceió", "Artes Visuais");

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(fundingCallMapper, never()).toResponseDTO(any());
    }

    @Test
    @DisplayName("Should propagate exception when repository fails on findByFilters")
    void shouldPropagateExceptionWhenFindByFiltersFails() {
        when(fundingCallRepository.findByFilters(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() ->
                fundingCallService.findByFilters(FundingSphere.FEDERAL, "Maceió", "Artes Visuais"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");

        verify(fundingCallMapper, never()).toResponseDTO(any());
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
    @DisplayName("Should throw exception when funding call is not found")
    void shouldThrowExceptionWhenNotFound() {
        Long id = 999L;

        when(fundingCallRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fundingCallService.closeFundingCall(id))
                .isInstanceOf(RuntimeException.class);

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
                "https://exemplo.gov.br/edital"
        );
    }

    private FundingCall buildValidEntity() {
        FundingCall entity = new FundingCall();
        entity.setTitle("Edital de Inovação 2025");
        entity.setFundingSphere(FundingSphere.FEDERAL);
        entity.setState("AL");
        entity.setCity("Maceió");
        entity.setArtisticArea("Artes Visuais");
        entity.setRegistrationDeadline(LocalDate.of(2025, 12, 31));
        entity.setFinancialCeiling(new BigDecimal("500000.00"));
        entity.setOfficialLink("https://exemplo.gov.br/edital");
        return entity;
    }

    private FundingCall buildEntity(Long id, String title) {
        FundingCall entity = new FundingCall();
        entity.setId(id);
        entity.setTitle(title);
        entity.setFundingSphere(FundingSphere.FEDERAL);
        entity.setCity("Maceió");
        entity.setArtisticArea("Artes Visuais");
        entity.setStatus(FundingCallStatus.ABERTO);
        return entity;
    }

    private FundingCall buildSavedEntity() {
        FundingCall entity = buildValidEntity();
        entity.setId(1L);
        entity.setStatus(FundingCallStatus.ABERTO);
        return entity;
    }

    private FundingCallResponseDTO buildValidResponseDTO() {
        return new FundingCallResponseDTO(
                1L,
                "Edital de Inovação 2025",
                FundingSphere.FEDERAL,
                "Maceió",
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                FundingCallStatus.ABERTO,
                "https://exemplo.gov.br/edital"
        );
    }

    private FundingCallResponseDTO buildResponseDTO(Long id, String title) {
        return new FundingCallResponseDTO(
                id,
                title,
                FundingSphere.FEDERAL,
                "Maceió",
                "Artes Visuais",
                LocalDate.of(2025, 12, 31),
                FundingCallStatus.ABERTO,
                "https://exemplo.gov.br/edital"
        );
    }
}