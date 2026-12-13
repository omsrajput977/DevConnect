package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolutionHelper skillResolutionHelper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            DeveloperMapper developerMapper,
            SkillResolutionHelper skillResolutionHelper
    ) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = findDeveloperOrThrow(id);
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        String normalizedSkill = SkillResolutionHelper.requireNonBlank(skill, "skill");
        return developerRepository.findBySkillName(normalizedSkill).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        SkillResolutionHelper.requireNonBlank(request.getName(), "name");
        String phoneNumber = SkillResolutionHelper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String email = SkillResolutionHelper.requireNonBlank(request.getEmail(), "email");
        SkillResolutionHelper.requireNonBlank(request.getBio(), "bio");
        validateExperience(request.getYearsOfExperience());

        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this phoneNumber already exists");
        }

        List<Skill> skills = skillResolutionHelper.resolveSkills(request.getSkills());
        Developer developer = developerMapper.toEntity(request, skills);
        Developer saved = developerRepository.saveAndFlush(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Developer existing = findDeveloperOrThrow(id);

        SkillResolutionHelper.requireNonBlank(request.getName(), "name");
        String phoneNumber = SkillResolutionHelper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String email = SkillResolutionHelper.requireNonBlank(request.getEmail(), "email");
        SkillResolutionHelper.requireNonBlank(request.getBio(), "bio");
        validateExperience(request.getYearsOfExperience());

        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this phoneNumber already exists");
        }

        List<Skill> skills = skillResolutionHelper.resolveSkills(request.getSkills());
        developerMapper.applyFullUpdate(existing, request, skills);
        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Developer existing = findDeveloperOrThrow(id);

        if (request.isNameSet()) {
            existing.setName(SkillResolutionHelper.requireNonBlank(request.getName(), "name"));
        }
        if (request.isPhoneNumberSet()) {
            String phoneNumber = SkillResolutionHelper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this phoneNumber already exists");
            }
            existing.setPhoneNumber(phoneNumber);
        }
        if (request.isEmailSet()) {
            String email = SkillResolutionHelper.requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email already exists");
            }
            existing.setEmail(email);
        }
        if (request.isBioSet()) {
            existing.setBio(SkillResolutionHelper.requireNonBlank(request.getBio(), "bio"));
        }
        if (request.isCitySet()) {
            existing.setCity(DeveloperMapper.trimToNull(request.getCity()));
        }
        if (request.isGithubUrlSet()) {
            existing.setGithubInURL(DeveloperMapper.trimToNull(request.getGithubUrl()));
        }
        if (request.isLinkedInUrlSet()) {
            existing.setLinkedInURL(DeveloperMapper.trimToNull(request.getLinkedInUrl()));
        }
        if (request.isYearsOfExperienceSet()) {
            validateExperience(request.getYearsOfExperience());
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isSkillsSet()) {
            existing.setSkills(skillResolutionHelper.resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id
                ));
    }

    private static void validateExperience(Double yearsOfExperience) {
        if (yearsOfExperience != null && yearsOfExperience < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "yearsOfExperience cannot be negative");
        }
    }
}
