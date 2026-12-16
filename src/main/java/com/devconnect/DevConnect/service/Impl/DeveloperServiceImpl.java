package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {

        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    // GET ALL DEVELOPERS
    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {

        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // GET DEVELOPER BY ID
    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {

        return DeveloperResponseDTO.from(
                findDeveloper(developerId));
    }

    // SEARCH DEVELOPERS BY SKILL
    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(
            String skill) {

        return developerRepository.findDevelopersBySkill(skill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // CREATE DEVELOPER
    @Override
    public DeveloperResponseDTO addDeveloper(
            CreateDeveloperRequestDTO requestDTO) {

        Developer developer = new Developer();

        applyFullRequest(developer, requestDTO);
        validateDuplicates(developer, null);

        return saveDeveloper(developer);
    }

    // PUT - FULL UPDATE
    @Override
    public DeveloperResponseDTO replaceDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO requestDTO) {

        Developer developer = findDeveloper(developerId);

        Developer candidate = new Developer();

        applyFullRequest(candidate, requestDTO);

        validateDuplicates(candidate, developerId);

        copyFields(candidate, developer);

        replaceSkills(developer, requestDTO.getSkillIds());

        developer.setUpdatedAt(LocalDateTime.now());

        return saveDeveloper(developer);
    }

    // PATCH - PARTIAL UPDATE
    @Override
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO requestDTO) {

        Developer developer = findDeveloper(developerId);

        Developer candidate = new Developer();

        copyFields(developer, candidate);

        if (requestDTO.getName() != null) {
            candidate.setName(requestDTO.getName());
        }

        if (requestDTO.getEmail() != null) {
            candidate.setEmail(requestDTO.getEmail());
        }

        if (requestDTO.getPhoneNumber() != null) {
            candidate.setPhoneNumber(requestDTO.getPhoneNumber());
        }

        if (requestDTO.getBio() != null) {
            candidate.setBio(requestDTO.getBio());
        }

        if (requestDTO.getCity() != null) {
            candidate.setCity(requestDTO.getCity());
        }

        if (requestDTO.getYearsOfExperience() != null) {
            candidate.setYearsOfExperience(
                    requestDTO.getYearsOfExperience());
        }

        if (requestDTO.getGitHubUrl() != null) {
            candidate.setGithubInURL(
                    normalizeOptional(requestDTO.getGitHubUrl()));
        }

        if (requestDTO.getLinkedInUrl() != null) {
            candidate.setLinkedInURL(
                    normalizeOptional(requestDTO.getLinkedInUrl()));
        }

        validateDuplicates(candidate, developerId);

        List<Skill> resolvedSkills = null;

        if (requestDTO.getSkillIds() != null) {
            resolvedSkills = resolveSkills(
                    requestDTO.getSkillIds());
        }

        copyFields(candidate, developer);

        if (resolvedSkills != null) {

            if (developer.getSkills() != null) {
                developer.getSkills().clear();
            }

            developer.setSkills(resolvedSkills);
        }

        developer.setUpdatedAt(LocalDateTime.now());

        return saveDeveloper(developer);
    }

    // SAVE DEVELOPER
    private DeveloperResponseDTO saveDeveloper(
            Developer developer) {

        try {
            return DeveloperResponseDTO.from(
                    developerRepository.saveAndFlush(developer));

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer data conflicts with an existing record",
                    exception);
        }
    }

    // FIND EXISTING DEVELOPER
    private Developer findDeveloper(Long developerId) {

        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with ID: " + developerId
                ));
    }

    // MAP CREATE AND PUT REQUESTS
    private void applyFullRequest(
            Developer developer,
            CreateDeveloperRequestDTO requestDTO) {

        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());

        developer.setYearsOfExperience(
                requestDTO.getYearsOfExperience());

        developer.setGithubInURL(
                normalizeOptional(requestDTO.getGitHubUrl()));

        developer.setLinkedInURL(
                normalizeOptional(requestDTO.getLinkedInUrl()));

        replaceSkills(developer, requestDTO.getSkillIds());
    }

    // COPY EDITABLE FIELDS ONLY
    private void copyFields(
            Developer source,
            Developer target) {

        target.setName(source.getName());
        target.setEmail(source.getEmail());
        target.setPhoneNumber(source.getPhoneNumber());
        target.setBio(source.getBio());
        target.setCity(source.getCity());

        target.setYearsOfExperience(
                source.getYearsOfExperience());

        target.setGithubInURL(source.getGithubInURL());
        target.setLinkedInURL(source.getLinkedInURL());
    }

    // RESOLVE SKILL IDS
    private List<Skill> resolveSkills(List<Long> skillIds) {

        List<Skill> skills = new ArrayList<>();

        if (skillIds == null) {
            return skills;
        }

        for (Long skillId : new LinkedHashSet<>(skillIds)) {

            Skill skill = skillRepository.findById(skillId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Skill not found with ID: " + skillId
                    ));

            skills.add(skill);
        }

        return skills;
    }

    // REPLACE SKILL ASSOCIATIONS
    private void replaceSkills(
            Developer developer,
            List<Long> skillIds) {

        List<Skill> skills = resolveSkills(skillIds);

        if (developer.getSkills() != null) {
            developer.getSkills().clear();
        }

        developer.setSkills(skills);
    }

    // NORMALIZE OPTIONAL URL FIELDS
    private String normalizeOptional(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    // VALIDATION AND DUPLICATE CHECKS
    private void validateDuplicates(
            Developer developer,
            Long id) {

        if (developer.getName() == null ||
                developer.getName().isBlank() ||
                developer.getEmail() == null ||
                developer.getEmail().isBlank() ||
                developer.getPhoneNumber() == null ||
                developer.getPhoneNumber().isBlank() ||
                developer.getBio() == null ||
                developer.getBio().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Required fields must not be blank"
            );
        }

        boolean duplicateEmail;
        boolean duplicatePhone;
        boolean duplicateGithub;
        boolean duplicateLinkedin;

        if (id == null) {

            duplicateEmail = developerRepository.existsByEmail(
                    developer.getEmail());

            duplicatePhone = developerRepository.existsByPhoneNumber(
                    developer.getPhoneNumber());

            duplicateGithub = developer.getGithubInURL() != null &&
                    developerRepository.existsByGithubInURL(
                            developer.getGithubInURL());

            duplicateLinkedin = developer.getLinkedInURL() != null &&
                    developerRepository.existsByLinkedInURL(
                            developer.getLinkedInURL());

        } else {

            duplicateEmail =
                    developerRepository.existsByEmailAndDeveloperIdNot(
                            developer.getEmail(), id);

            duplicatePhone =
                    developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                            developer.getPhoneNumber(), id);

            duplicateGithub = developer.getGithubInURL() != null &&
                    developerRepository.existsByGithubInURLAndDeveloperIdNot(
                            developer.getGithubInURL(), id);

            duplicateLinkedin = developer.getLinkedInURL() != null &&
                    developerRepository.existsByLinkedInURLAndDeveloperIdNot(
                            developer.getLinkedInURL(), id);
        }

        if (duplicateEmail) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        if (duplicatePhone) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number already exists");
        }

        if (duplicateGithub) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "GitHub URL already exists");
        }

        if (duplicateLinkedin) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "LinkedIn URL already exists");
        }
    }
}