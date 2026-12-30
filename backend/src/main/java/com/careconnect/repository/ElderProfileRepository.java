package com.careconnect.repository;

import com.careconnect.entity.ElderProfile;
import com.careconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ElderProfileRepository extends JpaRepository<ElderProfile, Long> {
    List<ElderProfile> findByFamilyUser(User familyUser);
    Optional<ElderProfile> findByIdAndFamilyUser(Long id, User familyUser);
}
