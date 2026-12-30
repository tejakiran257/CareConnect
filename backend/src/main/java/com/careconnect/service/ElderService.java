package com.careconnect.service;

import com.careconnect.dto.Dtos;
import com.careconnect.dto.ResponseDtos;
import com.careconnect.entity.ElderProfile;
import com.careconnect.entity.Role;
import com.careconnect.entity.User;
import com.careconnect.exception.ApiException;
import com.careconnect.repository.ElderProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ElderService {
    private final ElderProfileRepository elderRepository;
    private final CurrentUserService currentUserService;

    public ElderService(ElderProfileRepository elderRepository, CurrentUserService currentUserService) {
        this.elderRepository = elderRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ResponseDtos.ElderResponse create(Dtos.ElderRequest request) {
        User family = requireFamily();
        ElderProfile elder = new ElderProfile();
        elder.setFamilyUser(family);
        elder.setFullName(request.fullName());
        elder.setAge(request.age());
        elder.setMobilityNotes(request.mobilityNotes());
        elder.setMedicalConditions(request.medicalConditions());
        elder.setEmergencyContact(request.emergencyContact());
        elder.setHomeAddress(request.homeAddress());
        return toResponse(elderRepository.save(elder));
    }

    public List<ResponseDtos.ElderResponse> listMine() {
        return elderRepository.findByFamilyUser(requireFamily()).stream()
            .map(this::toResponse)
            .toList();
    }

    private User requireFamily() {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() != Role.FAMILY) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only families can manage elder profiles");
        }
        return user;
    }

    private ResponseDtos.ElderResponse toResponse(ElderProfile elder) {
        return new ResponseDtos.ElderResponse(
            elder.getId(), elder.getFullName(), elder.getAge(), elder.getMobilityNotes(),
            elder.getMedicalConditions(), elder.getEmergencyContact(), elder.getHomeAddress()
        );
    }
}
