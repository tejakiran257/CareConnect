package com.careconnect.service;

import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.entity.CompanionProfile;
import com.careconnect.entity.Role;
import com.careconnect.entity.User;
import com.careconnect.exception.ApiException;
import com.careconnect.repository.CompanionProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanionService {
    private final CompanionProfileRepository companionRepository;
    private final CurrentUserService currentUserService;

    public CompanionService(CompanionProfileRepository companionRepository,
                            CurrentUserService currentUserService) {
        this.companionRepository = companionRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ResponseDtos.CompanionResponse createProfile(Dtos.CompanionRequest request) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != Role.COMPANION) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only companions can create this profile");
        }
        if (companionRepository.findByUser(user).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Companion profile already exists");
        }
        CompanionProfile companion = new CompanionProfile();
        companion.setUser(user);
        companion.setVehicleModel(request.vehicleModel());
        companion.setVehicleNumber(request.vehicleNumber());
        companion.setLanguages(request.languages());
        companion.setCity(request.city());
        companion.setHourlyRate(request.hourlyRate());
        companion.setBio(request.bio());
        return toResponse(companionRepository.save(companion));
    }

    public List<ResponseDtos.CompanionResponse> listAvailable() {
        return companionRepository.findByAvailableTrueAndVerifiedTrue().stream()
            .map(this::toResponse)
            .toList();
    }

    public ResponseDtos.CompanionResponse getOne(Long id) {
        CompanionProfile companion = companionRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Companion not found"));
        return toResponse(companion);
    }

    @Transactional
    public void verify(Long id) {
        if (currentUserService.getCurrentUser().getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        CompanionProfile companion = companionRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Companion not found"));
        companion.setVerified(true);
    }

    private ResponseDtos.CompanionResponse toResponse(CompanionProfile companion) {
        return new ResponseDtos.CompanionResponse(
            companion.getId(), companion.getUser().getFullName(), companion.getCity(),
            companion.getLanguages(), companion.getVehicleModel(), companion.getVehicleNumber(),
            companion.getHourlyRate(), companion.getAverageRating(),
            companion.getTotalReviews(), companion.isVerified()
        );
    }
}
