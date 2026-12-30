package com.careconnect.repository;

import com.careconnect.entity.CompanionProfile;
import com.careconnect.entity.Review;
import com.careconnect.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCompanion(CompanionProfile companion);
    boolean existsByTrip(Trip trip);
}
