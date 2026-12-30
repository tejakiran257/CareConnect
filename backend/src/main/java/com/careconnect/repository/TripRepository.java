package com.careconnect.repository;

import com.careconnect.entity.CompanionProfile;
import com.careconnect.entity.Trip;
import com.careconnect.entity.TripStatus;
import com.careconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByFamilyUser(User familyUser);
    List<Trip> findByCompanion(CompanionProfile companion);

    @Query("""
        select count(t) > 0
        from Trip t
        where t.companion.id = :companionId
          and t.status <> com.careconnect.entity.TripStatus.CANCELLED
          and t.status <> com.careconnect.entity.TripStatus.COMPLETED
          and t.scheduledStart < :end
          and t.scheduledEnd > :start
        """)
    boolean hasOverlappingTrip(
        @Param("companionId") Long companionId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
}
