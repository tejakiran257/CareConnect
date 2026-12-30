package com.careconnect.config;

import com.careconnect.entity.CompanionProfile;
import com.careconnect.entity.ElderProfile;
import com.careconnect.entity.Role;
import com.careconnect.entity.User;
import com.careconnect.repository.CompanionProfileRepository;
import com.careconnect.repository.ElderProfileRepository;
import com.careconnect.repository.UserRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds sample users, verified companions, and an elder profile in dev mode
 * so the application is immediately testable after startup.
 */
@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CompanionProfileRepository companionRepository;
    private final ElderProfileRepository elderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
        UserRepository userRepository,
        CompanionProfileRepository companionRepository,
        ElderProfileRepository elderRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.companionRepository = companionRepository;
        this.elderRepository = elderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        userRepository.save(new User(
            "CareConnect Admin",
            "admin@careconnect.in",
            passwordEncoder.encode("Admin@123"),
            "+91-9800000001",
            Role.ADMIN
        ));

        User family = userRepository.save(new User(
            "Meera Nair",
            "meera@careconnect.in",
            passwordEncoder.encode("Family@123"),
            "+91-9800000002",
            Role.FAMILY
        ));

        ElderProfile elder = new ElderProfile();
        elder.setFamilyUser(family);
        elder.setFullName("Raghavan Nair");
        elder.setAge(76);
        elder.setMobilityNotes("Uses walking cane; prefers ground-floor wheelchair access at hospital");
        elder.setMedicalConditions("Mild hypertension, routine cardiology follow-up");
        elder.setEmergencyContact("+91-9800000002");
        elder.setHomeAddress("14, 2nd Cross, Indiranagar, Bengaluru");
        elderRepository.save(elder);

        User compOneUser = userRepository.save(new User(
            "Ananya Rao",
            "ananya@careconnect.in",
            passwordEncoder.encode("Care@123"),
            "+91-9800000003",
            Role.COMPANION
        ));

        CompanionProfile compOne = new CompanionProfile();
        compOne.setUser(compOneUser);
        compOne.setVehicleModel("Honda City (Wheelchair-friendly boot)");
        compOne.setVehicleNumber("KA-03-MN-4821");
        compOne.setLanguages("English, Kannada, Hindi");
        compOne.setCity("Bengaluru");
        compOne.setHourlyRate(new BigDecimal("450.00"));
        compOne.setBio("Certified geriatric care assistant with 6 years of hospital escort experience.");
        compOne.setVerified(true);
        compOne.setAvailable(true);
        compOne.setAverageRating(new BigDecimal("4.90"));
        compOne.setTotalReviews(18);
        companionRepository.save(compOne);

        User compTwoUser = userRepository.save(new User(
            "Rajesh Kulkarni",
            "rajesh@careconnect.in",
            passwordEncoder.encode("Care@123"),
            "+91-9800000004",
            Role.COMPANION
        ));

        CompanionProfile compTwo = new CompanionProfile();
        compTwo.setUser(compTwoUser);
        compTwo.setVehicleModel("Toyota Innova Crysta");
        compTwo.setVehicleNumber("KA-01-AB-9130");
        compTwo.setLanguages("English, Marathi, Hindi");
        compTwo.setCity("Bengaluru");
        compTwo.setHourlyRate(new BigDecimal("520.00"));
        compTwo.setBio("Trained in basic first aid and calm, patient hospital check-in support.");
        compTwo.setVerified(true);
        compTwo.setAvailable(true);
        compTwo.setAverageRating(new BigDecimal("4.80"));
        compTwo.setTotalReviews(12);
        companionRepository.save(compTwo);
    }
}
