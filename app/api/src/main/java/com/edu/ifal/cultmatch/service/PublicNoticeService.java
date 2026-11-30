package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.publicNotice.PublicNoticeRequestDTO;
import com.edu.ifal.cultmatch.dto.publicNotice.PublicNoticeResponseDTO;
import com.edu.ifal.cultmatch.entity.PublicNotice;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.enums.PublicNoticeStatus;
import com.edu.ifal.cultmatch.mapper.PublicNoticeMapper;
import com.edu.ifal.cultmatch.repository.PublicNoticeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PublicNoticeService {

    private final PublicNoticeRepository publicNoticeRepository;
    private final PublicNoticeMapper publicNoticeMapper;

    public PublicNoticeService(PublicNoticeRepository publicNoticeRepository, PublicNoticeMapper publicNoticeMapper) {
        this.publicNoticeRepository = publicNoticeRepository;
        this.publicNoticeMapper = publicNoticeMapper;
    }

    public PublicNoticeResponseDTO create(PublicNoticeRequestDTO request) {
        PublicNotice publicNotice = publicNoticeMapper.toEntity(request);

        publicNotice.setStatus(PublicNoticeStatus.OPEN);

        PublicNotice savedPublicNotice = publicNoticeRepository.save(publicNotice);
        return publicNoticeMapper.toResponseDTO(savedPublicNotice);
    }

    public List<PublicNoticeResponseDTO> findByFilters(
            FundingSphere fundingSphere,
            String city,
            String artisticArea) {
        List<PublicNotice> publicNotices = publicNoticeRepository.findByFilters(
                fundingSphere,
                city,
                artisticArea,
                PublicNoticeStatus.OPEN);

        return publicNotices.stream()
                .map(publicNoticeMapper::toResponseDTO)
                .toList();
    }

    public void closePublicNotice(Long id) {
        PublicNotice publicNotice = publicNoticeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Public notice not found: " + id));

        publicNotice.setStatus(PublicNoticeStatus.CLOSED);
        publicNoticeRepository.save(publicNotice);
    }
}
