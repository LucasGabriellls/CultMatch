package com.edu.ifal.cultmatch.controller;

import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallRequestDTO;
import com.edu.ifal.cultmatch.dto.fundingcall.FundingCallResponseDTO;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import com.edu.ifal.cultmatch.service.FundingCallService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/funding-calls")
public class FundingCallController {

    private final FundingCallService fundingCallService;

    public FundingCallController(FundingCallService fundingCallService) {
        this.fundingCallService = fundingCallService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FundingCallResponseDTO create(@Valid @RequestBody FundingCallRequestDTO request) {
        return fundingCallService.create(request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<FundingCallResponseDTO> findByFilters(
            @RequestParam(required = false) FundingSphere sphere,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String artisticArea) {
        return fundingCallService.findByFilters(
                sphere,
                city,
                artisticArea);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public FundingCallResponseDTO findById(@PathVariable Long id) {
        return fundingCallService.findById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public FundingCallResponseDTO update(@PathVariable Long id,
                                         @Valid @RequestBody FundingCallRequestDTO request) {
        return fundingCallService.update(id, request);
    }

    @PatchMapping("/{id}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@PathVariable Long id) {
        fundingCallService.closeFundingCall(id);
    }
}
