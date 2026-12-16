package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectByID(Long projectId) {
        return ProjectResponseDTO.from(findProject(projectId));
    }

    @Override
    public ProjectResponseDTO addProject(
            CreateProjectRequestDTO requestDTO) {

        Project project = new Project();

        applyFullRequest(project, requestDTO);
        validateProject(project);

        return ProjectResponseDTO.from(
                projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(
            Long projectId,
            UpdateProjectRequestDTO requestDTO) {

        Project project = findProject(projectId);

        applyFullRequest(project, requestDTO);
        validateProject(project);

        project.setUpdatedAt(LocalDateTime.now());

        return ProjectResponseDTO.from(
                projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(
            Long projectId,
            PatchProjectRequestDTO requestDTO) {

        Project project = findProject(projectId);

        if (requestDTO.getTitle() != null) {
            project.setTitle(requestDTO.getTitle());
        }

        if (requestDTO.getDescription() != null) {
            project.setDescription(requestDTO.getDescription());
        }

        if (requestDTO.getStatus() != null) {
            project.setStatus(requestDTO.getStatus());
        }

        if (requestDTO.getOwnerId() != null) {
            project.setOwner(findOwner(requestDTO.getOwnerId()));
        }

        validateProject(project);

        project.setUpdatedAt(LocalDateTime.now());

        return ProjectResponseDTO.from(
                projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(
            Long developerId) {

        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found");
        }

        return projectRepository
                .findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(
            String skill) {

        return projectRepository.findProjectsBySkill(skill)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));
    }

    private Developer findOwner(Long ownerId) {

        if (ownerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner ID is required");
        }

        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Owner developer not found"));
    }

    private void applyFullRequest(
            Project project,
            CreateProjectRequestDTO requestDTO) {

        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(findOwner(requestDTO.getOwnerId()));
    }

    private void validateProject(Project project) {

        if (project.getTitle() == null ||
                project.getTitle().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project title is required");
        }

        if (project.getDescription() == null ||
                project.getDescription().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project description is required");
        }

        if (project.getStatus() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project status is required");
        }

        if (project.getOwner() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project owner is required");
        }
    }
}