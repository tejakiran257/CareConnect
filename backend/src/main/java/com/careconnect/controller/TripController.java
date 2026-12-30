package com.careconnect.controller;

import com.careconnect.dto.ApiResponse;
import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.service.TripService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResponseDtos.TripResponse>> book(
        @Valid @RequestBody Dtos.TripRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>(tripService.book(request), "Trip booked"));
    }

    @GetMapping
    public ApiResponse<List<ResponseDtos.TripResponse>> listMine() {
        return new ApiResponse<>(tripService.listMine(), "Trips");
    }

    @GetMapping("/{id}")
    public ApiResponse<ResponseDtos.TripResponse> get(@PathVariable Long id) {
        return new ApiResponse<>(tripService.get(id), "Trip details");
    }

    @PatchMapping("/{id}/confirm")
    public ApiResponse<ResponseDtos.TripResponse> confirm(@PathVariable Long id) {
        return new ApiResponse<>(tripService.confirm(id), "Trip confirmed");
    }

    @PatchMapping("/{id}/pickup")
    public ApiResponse<ResponseDtos.TripResponse> pickup(
        @PathVariable Long id, @Valid @RequestBody Dtos.OtpRequest request
    ) {
        return new ApiResponse<>(tripService.pickup(id, request), "Pickup verified");
    }

    @PatchMapping("/{id}/hospital")
    public ApiResponse<ResponseDtos.TripResponse> arrive(@PathVariable Long id) {
        return new ApiResponse<>(tripService.arriveAtHospital(id), "At hospital");
    }

    @PatchMapping("/{id}/complete")
    public ApiResponse<ResponseDtos.TripResponse> complete(@PathVariable Long id) {
        return new ApiResponse<>(tripService.complete(id), "Trip completed");
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<ResponseDtos.TripResponse> cancel(@PathVariable Long id) {
        return new ApiResponse<>(tripService.cancel(id), "Trip cancelled");
    }
}
