package com.careconnect.dto;

import com.careconnect.entity.PaymentStatus;
import com.careconnect.entity.TripStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class ResponseDtos {
    private ResponseDtos() {}

    public record ElderResponse(Long id, String fullName, int age, String mobilityNotes,
                                String medicalConditions, String emergencyContact, String homeAddress) {}

    public record CompanionResponse(Long id, String fullName, String city, String languages,
                                    String vehicleModel, String vehicleNumber, BigDecimal hourlyRate,
                                    BigDecimal averageRating, int totalReviews, boolean verified) {}

    public record TripResponse(Long id, TripStatus status, Long elderId, String elderName,
                               Long companionId, String companionName, String pickupAddress,
                               String hospitalName, String hospitalAddress, LocalDateTime scheduledStart,
                               LocalDateTime scheduledEnd, BigDecimal totalFare,
                               LocalDateTime bookedAt, LocalDateTime confirmedAt,
                               LocalDateTime pickedUpAt, LocalDateTime atHospitalAt,
                               LocalDateTime completedAt, String pickupOtp) {}

    public record PaymentResponse(Long id, Long tripId, String razorpayOrderId,
                                  BigDecimal amount, String currency, PaymentStatus status) {}

    public record ReviewResponse(Long id, Long tripId, Long companionId, int rating,
                                 String comment, java.time.LocalDateTime createdAt) {}
}
