package com.careconnect.controller;

import com.careconnect.dto.ApiResponse;
import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips/{tripId}/review")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResponseDtos.ReviewResponse>> create(
        @PathVariable Long tripId,
        @Valid @RequestBody Dtos.ReviewRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>(reviewService.create(tripId, request), "Review submitted"));
    }
}
