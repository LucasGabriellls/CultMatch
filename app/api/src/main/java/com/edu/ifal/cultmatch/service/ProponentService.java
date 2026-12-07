package com.edu.ifal.cultmatch.service;

import com.edu.ifal.cultmatch.dto.proponent.ProponentRequestDTO;
import com.edu.ifal.cultmatch.dto.proponent.ProponentResponseDTO;
import com.edu.ifal.cultmatch.entity.Proponent;
import com.edu.ifal.cultmatch.exception.BusinessRuleException;
import com.edu.ifal.cultmatch.exception.ResourceNotFoundException;
import com.edu.ifal.cultmatch.mapper.ProponentMapper;
import com.edu.ifal.cultmatch.repository.ProponentRepository;
import com.edu.ifal.cultmatch.security.SecurityOwnership;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProponentService {

    private final ProponentRepository proponentRepository;
    private final ProponentMapper proponentMapper;

    public ProponentService(ProponentRepository proponentRepository,
                            ProponentMapper proponentMapper) {
        this.proponentRepository = proponentRepository;
        this.proponentMapper = proponentMapper;
    }

    @Transactional
    public ProponentResponseDTO create(ProponentRequestDTO request) {
        Proponent proponent = Proponent.create(
                request.name(),
                request.legalNature(),
                request.document(),
                request.state(),
                request.city(),
                request.artisticArea(),
                request.experienceYears(),
                request.cnaes());

        if (proponentRepository.existsByDocument(proponent.getDocument())) {
            throw new BusinessRuleException("Já existe um proponente cadastrado com este documento.");
        }

        Proponent saved = proponentRepository.save(proponent);
        return proponentMapper.toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public ProponentResponseDTO findById(Long id) {
        SecurityOwnership.requireProponent(id);
        Proponent proponent = proponentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proponente não encontrado com id: " + id));
        return proponentMapper.toResponseDTO(proponent);
    }

    @Transactional
    public ProponentResponseDTO update(Long id, ProponentRequestDTO request) {
        SecurityOwnership.requireProponent(id);
        Proponent proponent = proponentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proponente não encontrado com id: " + id));
        String previousDocument = proponent.getDocument();

        proponent.update(
                request.name(),
                request.legalNature(),
                request.document(),
                request.state(),
                request.city(),
                request.artisticArea(),
                request.experienceYears(),
                request.cnaes());

        if (!proponent.getDocument().equals(previousDocument)
                && proponentRepository.existsByDocument(proponent.getDocument())) {
            throw new BusinessRuleException("Já existe um proponente cadastrado com este documento.");
        }

        Proponent saved = proponentRepository.save(proponent);
        return proponentMapper.toResponseDTO(saved);
    }
}
