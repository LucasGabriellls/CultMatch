package com.edu.ifal.cultmatch.controller;

import com.edu.ifal.cultmatch.dto.proponent.ProponentRequestDTO;
import com.edu.ifal.cultmatch.dto.proponent.ProponentResponseDTO;
import com.edu.ifal.cultmatch.service.ProponentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/proponents")
public class ProponentController {

    private final ProponentService proponentService;

    public ProponentController(ProponentService proponentService) {
        this.proponentService = proponentService;
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProponentResponseDTO findById(@PathVariable Long id) {
        return proponentService.findById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProponentResponseDTO update(@PathVariable Long id,
                                       @Valid @RequestBody ProponentRequestDTO request) {
        return proponentService.update(id, request);
    }
}
