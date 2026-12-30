package com.careconnect.controller;

import com.careconnect.dto.ApiResponse;
import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips/{tripId}/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/order")
    public ApiResponse<ResponseDtos.PaymentResponse> createOrder(@PathVariable Long tripId) {
        return new ApiResponse<>(paymentService.createOrder(tripId), "Payment order created");
    }

    @PostMapping("/verify")
    public ApiResponse<ResponseDtos.PaymentResponse> verify(
        @PathVariable Long tripId,
        @Valid @RequestBody Dtos.PaymentVerificationRequest request
    ) {
        return new ApiResponse<>(paymentService.verify(tripId, request), "Payment verified");
    }
}
