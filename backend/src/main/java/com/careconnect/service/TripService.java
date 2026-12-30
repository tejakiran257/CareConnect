package com.careconnect.service;

import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.entity.*;
import com.careconnect.exception.ApiException;
import com.careconnect.repository.CompanionProfileRepository;
import com.careconnect.repository.ElderProfileRepository;
import com.careconnect.repository.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TripService {
    private final TripRepository tripRepository;
    private final ElderProfileRepository elderRepository;
    private final CompanionProfileRepository companionRepository;
    private final CurrentUserService currentUserService;
    private final SecureRandom random = new SecureRandom();

    public TripService(TripRepository tripRepository, ElderProfileRepository elderRepository,
                       CompanionProfileRepository companionRepository,
                       CurrentUserService currentUserService) {
        this.tripRepository = tripRepository;
        this.elderRepository = elderRepository;
        this.companionRepository = companionRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ResponseDtos.TripResponse book(Dtos.TripRequest request) {
        User family = currentUserService.getCurrentUser();
        if (family.getRole() != Role.FAMILY) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only families can book trips");
        }
        if (!request.scheduledEnd().isAfter(request.scheduledStart())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Trip end must be after trip start");
        }
        if (request.scheduledStart().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Trip start cannot be in the past");
        }

        ElderProfile elder = elderRepository.findByIdAndFamilyUser(request.elderId(), family)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Elder profile not found"));
        CompanionProfile companion = companionRepository.findWithLockById(request.companionId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Companion not found"));
        if (!companion.isVerified() || !companion.isAvailable()) {
            throw new ApiException(HttpStatus.CONFLICT, "Companion is not available");
        }
        if (tripRepository.hasOverlappingTrip(companion.getId(), request.scheduledStart(), request.scheduledEnd())) {
            throw new ApiException(HttpStatus.CONFLICT, "Companion already has an overlapping trip");
        }

        long minutes = Duration.between(request.scheduledStart(), request.scheduledEnd()).toMinutes();
        long billableHours = (minutes + 59) / 60;
        BigDecimal fare = companion.getHourlyRate()
            .multiply(BigDecimal.valueOf(billableHours))
            .setScale(2, RoundingMode.HALF_UP);

        Trip trip = new Trip();
        trip.setFamilyUser(family);
        trip.setElder(elder);
        trip.setCompanion(companion);
        trip.setPickupAddress(request.pickupAddress());
        trip.setHospitalName(request.hospitalName());
        trip.setHospitalAddress(request.hospitalAddress());
        trip.setScheduledStart(request.scheduledStart());
        trip.setScheduledEnd(request.scheduledEnd());
        trip.setSpecialInstructions(request.specialInstructions());
        trip.setPickupOtp(String.format("%06d", random.nextInt(1_000_000)));
        trip.setTotalFare(fare);
        return toResponse(tripRepository.save(trip), family);
    }

    public List<ResponseDtos.TripResponse> listMine() {
        User user = currentUserService.getCurrentUser();
        List<Trip> trips = switch (user.getRole()) {
            case FAMILY -> tripRepository.findByFamilyUser(user);
            case COMPANION -> {
                CompanionProfile companion = companionRepository.findByUser(user)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Companion profile not found"));
                yield tripRepository.findByCompanion(companion);
            }
            case ADMIN -> tripRepository.findAll();
        };
        return trips.stream().map(trip -> toResponse(trip, user)).toList();
    }

    public ResponseDtos.TripResponse get(Long id) {
        User user = currentUserService.getCurrentUser();
        Trip trip = findVisibleTrip(id, user);
        return toResponse(trip, user);
    }

    @Transactional
    public ResponseDtos.TripResponse confirm(Long id) {
        Trip trip = requireCompanionTrip(id);
        requireStatus(trip, TripStatus.BOOKED);
        trip.setStatus(TripStatus.CONFIRMED);
        trip.setConfirmedAt(LocalDateTime.now());
        return toResponse(trip, currentUserService.getCurrentUser());
    }

    @Transactional
    public ResponseDtos.TripResponse pickup(Long id, Dtos.OtpRequest request) {
        Trip trip = requireCompanionTrip(id);
        requireStatus(trip, TripStatus.CONFIRMED);
        if (!trip.getPickupOtp().equals(request.otp())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid pickup OTP");
        }
        trip.setStatus(TripStatus.PICKED_UP);
        trip.setPickedUpAt(LocalDateTime.now());
        return toResponse(trip, currentUserService.getCurrentUser());
    }

    @Transactional
    public ResponseDtos.TripResponse arriveAtHospital(Long id) {
        Trip trip = requireCompanionTrip(id);
        requireStatus(trip, TripStatus.PICKED_UP);
        trip.setStatus(TripStatus.AT_HOSPITAL);
        trip.setAtHospitalAt(LocalDateTime.now());
        return toResponse(trip, currentUserService.getCurrentUser());
    }

    @Transactional
    public ResponseDtos.TripResponse complete(Long id) {
        Trip trip = requireCompanionTrip(id);
        requireStatus(trip, TripStatus.AT_HOSPITAL);
        trip.setStatus(TripStatus.COMPLETED);
        trip.setCompletedAt(LocalDateTime.now());
        return toResponse(trip, currentUserService.getCurrentUser());
    }

    @Transactional
    public ResponseDtos.TripResponse cancel(Long id) {
        User user = currentUserService.getCurrentUser();
        Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found"));
        boolean familyOwner = user.getRole() == Role.FAMILY && trip.getFamilyUser().getId().equals(user.getId());
        if (!familyOwner && user.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot cancel this trip");
        }
        if (trip.getStatus() == TripStatus.COMPLETED || trip.getStatus() == TripStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "Trip cannot be cancelled");
        }
        trip.setStatus(TripStatus.CANCELLED);
        trip.setCancelledAt(LocalDateTime.now());
        return toResponse(trip, user);
    }

    private Trip requireCompanionTrip(Long id) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != Role.COMPANION) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Companion access required");
        }
        CompanionProfile companion = companionRepository.findByUser(user)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Companion profile not found"));
        Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found"));
        if (!trip.getCompanion().getId().equals(companion.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Trip belongs to another companion");
        }
        return trip;
    }

    private Trip findVisibleTrip(Long id, User user) {
        Trip trip = tripRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found"));
        if (user.getRole() == Role.ADMIN) return trip;
        if (user.getRole() == Role.FAMILY &&
            trip.getFamilyUser().getId().equals(user.getId())) return trip;
        if (user.getRole() == Role.COMPANION) {
            CompanionProfile companion = companionRepository.findByUser(user).orElse(null);
            if (companion != null && trip.getCompanion().getId().equals(companion.getId())) return trip;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "Trip is not visible to you");
    }

    private void requireStatus(Trip trip, TripStatus status) {
        if (trip.getStatus() != status) {
            throw new ApiException(HttpStatus.CONFLICT,
                "Trip must be " + status + " before this action");
        }
    }

    private ResponseDtos.TripResponse toResponse(Trip trip, User viewer) {
        String visibleOtp = viewer.getRole() == Role.FAMILY ? trip.getPickupOtp() : null;
        return new ResponseDtos.TripResponse(
            trip.getId(), trip.getStatus(), trip.getElder().getId(), trip.getElder().getFullName(),
            trip.getCompanion().getId(), trip.getCompanion().getUser().getFullName(),
            trip.getPickupAddress(), trip.getHospitalName(), trip.getHospitalAddress(),
            trip.getScheduledStart(), trip.getScheduledEnd(), trip.getTotalFare(),
            trip.getBookedAt(), trip.getConfirmedAt(), trip.getPickedUpAt(),
            trip.getAtHospitalAt(), trip.getCompletedAt(), visibleOtp
        );
    }
}
