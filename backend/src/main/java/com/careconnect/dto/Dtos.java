package com.careconnect.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class Dtos {
    private Dtos() {}

    public record CompanionRequest(
        @NotBlank @Size(max = 100) String vehicleModel,
        @NotBlank @Size(max = 30) String vehicleNumber,
        @NotBlank @Size(max = 150) String languages,
        @NotBlank @Size(max = 80) String city,
        @NotNull @DecimalMin("0.01") BigDecimal hourlyRate,
        @Size(max = 500) String bio
    ) {}

    public record ElderRequest(
        @NotBlank @Size(max = 100) String fullName,
        @Min(1) @Max(120) int age,
        @Size(max = 255) String mobilityNotes,
        @Size(max = 500) String medicalConditions,
        @NotBlank @Size(max = 30) String emergencyContact,
        @NotBlank @Size(max = 300) String homeAddress
    ) {}

    public record TripRequest(
        @NotNull Long elderId,
        @NotNull Long companionId,
        @NotBlank @Size(max = 300) String pickupAddress,
        @NotBlank @Size(max = 150) String hospitalName,
        @NotBlank @Size(max = 300) String hospitalAddress,
        @NotNull LocalDateTime scheduledStart,
        @NotNull LocalDateTime scheduledEnd,
        @Size(max = 500) String specialInstructions
    ) {}

    public record OtpRequest(@NotBlank @Pattern(regexp = "\\d{6}") String otp) {}

    public record ReviewRequest(
        @Min(1) @Max(5) int rating,
        @Size(max = 600) String comment
    ) {}

    public record PaymentVerificationRequest(
        @NotBlank String razorpayPaymentId,
        @NotBlank String razorpaySignature
    ) {}
}
