package com.careconnect.service;

import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.entity.Payment;
import com.careconnect.entity.PaymentStatus;
import com.careconnect.entity.Role;
import com.careconnect.entity.Trip;
import com.careconnect.entity.User;
import com.careconnect.exception.ApiException;
import com.careconnect.repository.PaymentRepository;
import com.careconnect.repository.TripRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final TripRepository tripRepository;
    private final CurrentUserService currentUserService;
    private final String razorpaySecret;

    public PaymentService(PaymentRepository paymentRepository, TripRepository tripRepository,
                          CurrentUserService currentUserService,
                          @Value("${app.razorpay.key-secret}") String razorpaySecret) {
        this.paymentRepository = paymentRepository;
        this.tripRepository = tripRepository;
        this.currentUserService = currentUserService;
        this.razorpaySecret = razorpaySecret;
    }

    @Transactional
    public ResponseDtos.PaymentResponse createOrder(Long tripId) {
        Trip trip = visibleTrip(tripId);
        if (paymentRepository.findByTrip(trip).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Payment order already exists");
        }
        Payment payment = new Payment();
        payment.setTrip(trip);
        payment.setRazorpayOrderId("order_" + UUID.randomUUID().toString().replace("-", ""));
        payment.setAmount(trip.getTotalFare());
        payment.setCurrency("INR");
        payment.setStatus(PaymentStatus.CREATED);
        paymentRepository.save(payment);
        return toResponse(payment);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public ResponseDtos.PaymentResponse verify(Long tripId, Dtos.PaymentVerificationRequest request) {
        Trip trip = visibleTrip(tripId);
        Payment payment = paymentRepository.findByTrip(trip)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment order not found"));

        String expected = hmacSha256(
            payment.getRazorpayOrderId() + "|" + request.razorpayPaymentId(),
            razorpaySecret
        );
        if (!expected.equalsIgnoreCase(request.razorpaySignature())) {
            payment.setStatus(PaymentStatus.FAILED);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Razorpay signature");
        }
        payment.setRazorpayPaymentId(request.razorpayPaymentId());
        payment.setRazorpaySignature(request.razorpaySignature());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        return toResponse(payment);
    }

    private Trip visibleTrip(Long tripId) {
        User user = currentUserService.getCurrentUser();
        Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found"));
        if (user.getRole() == Role.FAMILY &&
            trip.getFamilyUser().getId().equals(user.getId())) return trip;
        if (user.getRole() == Role.ADMIN) return trip;
        throw new ApiException(HttpStatus.FORBIDDEN, "Payment is only available to the family");
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not verify payment signature");
        }
    }

    private ResponseDtos.PaymentResponse toResponse(Payment payment) {
        return new ResponseDtos.PaymentResponse(
            payment.getId(), payment.getTrip().getId(), payment.getRazorpayOrderId(),
            payment.getAmount(), payment.getCurrency(), payment.getStatus()
        );
    }
}
