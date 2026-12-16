package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null
                || isBlank(request.getName())
                || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber())
                || isBlank(request.getBio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "name, email, phoneNumber, and bio are required"
            );
        }

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();

        if (developerRepository.findByEmail(email).isPresent()
                || developerRepository.findByPhoneNumber(phoneNumber).isPresent()) {
            return null;
        }

        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(request.getBio().trim());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(
                request.getYearsOfExperience() != null ? request.getYearsOfExperience().doubleValue() : null
        );
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        if (request == null
                || isBlank(request.getName())
                || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber())
                || isBlank(request.getBio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "name, email, phoneNumber, and bio are required"
            );
        }

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();

        checkEmailConflict(email, id);
        checkPhoneConflict(phoneNumber, id);

        existing.setName(request.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(request.getBio().trim());
        existing.setCity(request.getCity());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setGithubInURL(request.getGithubUrl());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        if (request == null) {
            return toResponse(existing);
        }

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name cannot be blank");
            }
            existing.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email cannot be blank");
            }
            String email = request.getEmail().trim();
            checkEmailConflict(email, id);
            existing.setEmail(email);
        }
        if (request.getPhoneNumber() != null) {
            if (request.getPhoneNumber().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phoneNumber cannot be blank");
            }
            String phoneNumber = request.getPhoneNumber().trim();
            checkPhoneConflict(phoneNumber, id);
            existing.setPhoneNumber(phoneNumber);
        }
        if (request.getBio() != null) {
            if (request.getBio().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bio cannot be blank");
            }
            existing.setBio(request.getBio().trim());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            existing.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getSkills() != null) {
            existing.setSkills(resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    private void checkEmailConflict(String email, Long currentId) {
        Optional<Developer> existing = developerRepository.findByEmail(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
    }

    private void checkPhoneConflict(String phoneNumber, Long currentId) {
        Optional<Developer> existing = developerRepository.findByPhoneNumber(phoneNumber);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use");
        }
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return new ArrayList<>();
        }
        List<Skill> skills = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmed = rawName.trim();
            if (!seen.add(trimmed.toLowerCase())) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed)));
            skills.add(skill);
        }
        return skills;
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setSkills(
                developer.getSkills() == null
                        ? List.of()
                        : developer.getSkills().stream().map(Skill::getName).toList()
        );
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
