package com.careconnect.repository;

import com.careconnect.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class TripRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanionProfileRepository companionRepository;

    @Autowired
    private ElderProfileRepository elderRepository;

    @Autowired
    private TripRepository tripRepository;

    @Test
    void detectsOverlappingCompanionTrip() {
        User family = userRepository.save(new User("Family", "family@test.com", "hash", "123", Role.FAMILY));
        User companionUser = userRepository.save(new User("Companion", "companion@test.com", "hash", "456", Role.COMPANION));

        CompanionProfile companion = new CompanionProfile();
        companion.setUser(companionUser);
        companion.setVehicleModel("Toyota");
        companion.setVehicleNumber("KA01AB1234");
        companion.setLanguages("English");
        companion.setCity("Bengaluru");
        companion.setHourlyRate(BigDecimal.valueOf(500));
        companion = companionRepository.save(companion);

        ElderProfile elder = new ElderProfile();
        elder.setFamilyUser(family);
        elder.setFullName("Grandparent");
        elder.setAge(72);
        elder.setEmergencyContact("123");
        elder.setHomeAddress("Home");
        elder = elderRepository.save(elder);

        LocalDateTime start = LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(2);
        Trip trip = new Trip();
        trip.setFamilyUser(family);
        trip.setElder(elder);
        trip.setCompanion(companion);
        trip.setPickupAddress("Home");
        trip.setHospitalName("Hospital");
        trip.setHospitalAddress("Clinic");
        trip.setScheduledStart(start);
        trip.setScheduledEnd(end);
        trip.setPickupOtp("123456");
        trip.setTotalFare(BigDecimal.valueOf(1000));
        tripRepository.save(trip);

        assertThat(tripRepository.hasOverlappingTrip(
            companion.getId(), start.plusMinutes(30), end.plusMinutes(30)
        )).isTrue();

        assertThat(tripRepository.hasOverlappingTrip(
            companion.getId(), end.plusMinutes(1), end.plusHours(1)
        )).isFalse();
    }
}
