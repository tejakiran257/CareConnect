package com.careconnect.service;

import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.entity.CompanionProfile;
import com.careconnect.entity.Role;
import com.careconnect.entity.Trip;
import com.careconnect.entity.TripStatus;
import com.careconnect.entity.Review;
import com.careconnect.entity.User;
import com.careconnect.exception.ApiException;
import com.careconnect.repository.CompanionProfileRepository;
import com.careconnect.repository.ReviewRepository;
import com.careconnect.repository.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final TripRepository tripRepository;
    private final CompanionProfileRepository companionRepository;
    private final CurrentUserService currentUserService;

    public ReviewService(ReviewRepository reviewRepository, TripRepository tripRepository,
                         CompanionProfileRepository companionRepository,
                         CurrentUserService currentUserService) {
        this.reviewRepository = reviewRepository;
        this.tripRepository = tripRepository;
        this.companionRepository = companionRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ResponseDtos.ReviewResponse create(Long tripId, Dtos.ReviewRequest request) {
        User family = currentUserService.getCurrentUser();
        if (family.getRole() != Role.FAMILY) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only families can review trips");
        }
        Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found"));
        if (!trip.getFamilyUser().getId().equals(family.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Trip belongs to another family");
        }
        if (trip.getStatus() != TripStatus.COMPLETED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only completed trips can be reviewed");
        }
        if (reviewRepository.existsByTrip(trip)) {
            throw new ApiException(HttpStatus.CONFLICT, "This trip has already been reviewed");
        }

        Review review = new Review();
        review.setTrip(trip);
        review.setFamilyUser(family);
        review.setCompanion(trip.getCompanion());
        review.setRating(request.rating());
        review.setComment(request.comment());
        reviewRepository.save(review);

        CompanionProfile companion = trip.getCompanion();
        int newCount = companion.getTotalReviews() + 1;
        BigDecimal newAverage = companion.getAverageRating()
            .multiply(BigDecimal.valueOf(companion.getTotalReviews()))
            .add(BigDecimal.valueOf(request.rating()))
            .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);
        companion.setTotalReviews(newCount);
        companion.setAverageRating(newAverage);
        companionRepository.save(companion);
        return new ResponseDtos.ReviewResponse(
            review.getId(), trip.getId(), trip.getCompanion().getId(),
            review.getRating(), review.getComment(), review.getCreatedAt()
        );
    }
}
