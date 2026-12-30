package com.careconnect.controller;

import com.careconnect.dto.ApiResponse;
import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.service.CompanionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companions")
public class CompanionController {
    private final CompanionService companionService;

    public CompanionController(CompanionService companionService) {
        this.companionService = companionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResponseDtos.CompanionResponse>> create(
        @Valid @RequestBody Dtos.CompanionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>(companionService.createProfile(request), "Companion profile created"));
    }

    @GetMapping
    public ApiResponse<List<ResponseDtos.CompanionResponse>> listAvailable() {
        return new ApiResponse<>(companionService.listAvailable(), "Available companions");
    }

    @GetMapping("/{id}")
    public ApiResponse<ResponseDtos.CompanionResponse> getOne(@PathVariable Long id) {
        return new ApiResponse<>(companionService.getOne(id), "Companion details");
    }

    @PatchMapping("/{id}/verify")
    public ApiResponse<Void> verify(@PathVariable Long id) {
        companionService.verify(id);
        return new ApiResponse<>(null, "Companion verified");
    }
}
