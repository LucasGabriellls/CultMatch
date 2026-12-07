package com.edu.ifal.cultmatch.controller;

import com.edu.ifal.cultmatch.dto.matching.EligibilityMatchResponseDTO;
import com.edu.ifal.cultmatch.service.MatchingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/proponents/{proponentId}/matches")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @GetMapping
    public ResponseEntity<List<EligibilityMatchResponseDTO>> findMatches(
            @PathVariable Long proponentId) {
        return ResponseEntity.ok(matchingService.findMatchesForProponent(proponentId));
    }

    @GetMapping("/{fundingCallId}")
    public ResponseEntity<EligibilityMatchResponseDTO> evaluateSingleCall(
            @PathVariable Long proponentId,
            @PathVariable Long fundingCallId) {
        return ResponseEntity.ok(matchingService.evaluateSingleCall(proponentId, fundingCallId));
    }
}
