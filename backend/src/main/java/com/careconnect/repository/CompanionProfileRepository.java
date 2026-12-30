package com.careconnect.repository;

import com.careconnect.entity.CompanionProfile;
import com.careconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface CompanionProfileRepository extends JpaRepository<CompanionProfile, Long> {
    Optional<CompanionProfile> findByUser(User user);
    List<CompanionProfile> findByAvailableTrueAndVerifiedTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompanionProfile> findWithLockById(Long id);
}
