package com.careconnect.controller;

import com.careconnect.dto.ApiResponse;
import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.service.ElderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/elders")
public class ElderController {
    private final ElderService elderService;

    public ElderController(ElderService elderService) {
        this.elderService = elderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResponseDtos.ElderResponse>> create(
        @Valid @RequestBody Dtos.ElderRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>(elderService.create(request), "Elder profile created"));
    }

    @GetMapping
    public ApiResponse<List<ResponseDtos.ElderResponse>> listMine() {
        return new ApiResponse<>(elderService.listMine(), "Elder profiles");
    }
}
