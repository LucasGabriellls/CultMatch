package com.edu.ifal.cultmatch.controller;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.service.FundingCallService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/funding-calls")
public class FundingCallController {

    private final FundingCallService fundingCallService;

    public FundingCallController(FundingCallService fundingCallService) {
        this.fundingCallService = fundingCallService;
    }

    @PostMapping
    public ResponseEntity<FundingCallResponseDTO> create(@Valid @RequestBody FundingCallRequestDTO request) {
        FundingCallResponseDTO response = fundingCallService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FundingCallResponseDTO>> findByFilters(
            @RequestParam(required = false) FundingSphere sphere,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String artisticArea) {
        List<FundingCallResponseDTO> responses = fundingCallService.findByFilters(
                sphere,
                city,
                artisticArea);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FundingCallResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(fundingCallService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FundingCallResponseDTO> update(@PathVariable Long id,
                                                          @Valid @RequestBody FundingCallRequestDTO request) {
        return ResponseEntity.ok(fundingCallService.update(id, request));
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<Void> close(@PathVariable Long id) {
        fundingCallService.closeFundingCall(id);
        return ResponseEntity.noContent().build();
    }
}
