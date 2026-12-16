
package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {

        this.projectService = projectService;
    }

    // CREATE PROJECT
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(
            @Valid @RequestBody CreateProjectRequestDTO requestDTO) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.addProject(requestDTO));
    }

    // GET ALL PROJECTS
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {

        return ResponseEntity.ok(
                projectService.getAllProjects());
    }

    // GET PROJECT BY ID
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> getProjectByID(
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectService.getProjectByID(projectId));
    }

    // PUT - FULL UPDATE
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequestDTO requestDTO) {

        return ResponseEntity.ok(
                projectService.replaceProject(
                        projectId, requestDTO));
    }

    // PATCH - PARTIAL UPDATE
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody PatchProjectRequestDTO requestDTO) {

        return ResponseEntity.ok(
                projectService.updateProject(
                        projectId, requestDTO));
    }

    // GET PROJECTS BY DEVELOPER ID
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(
            @PathVariable Long developerId) {

        return ResponseEntity.ok(
                projectService.getProjectsByDeveloperId(developerId));
    }

    @GetMapping("/search")
public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(
        @RequestParam("skill") String skill) {
    return ResponseEntity.ok(
            projectService.getProjectsBySkill(skill));
}
}
