
package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(
            DeveloperService developerService) {

        this.developerService = developerService;
    }

    // CREATE DEVELOPER
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO requestDTO) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(developerService.addDeveloper(requestDTO));
    }

    // GET ALL DEVELOPERS
    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {

        return ResponseEntity.ok(
                developerService.getAllDevelopers());
    }

    // GET DEVELOPER BY ID
    @GetMapping("/{developerId}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(
            @PathVariable Long developerId) {

        return ResponseEntity.ok(
                developerService.getDeveloperByID(developerId));
    }

    // SEARCH DEVELOPERS BY SKILL
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill) {

        return ResponseEntity.ok(
                developerService.getDevelopersBySkill(skill));
    }

    // PUT - FULL UPDATE
    @PutMapping("/{developerId}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long developerId,
            @Valid @RequestBody UpdateDeveloperRequestDTO requestDTO) {

        return ResponseEntity.ok(
                developerService.replaceDeveloper(
                        developerId, requestDTO));
    }

    // PATCH - PARTIAL UPDATE
    @PatchMapping("/{developerId}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long developerId,
            @Valid @RequestBody PatchDeveloperRequestDTO requestDTO) {

        return ResponseEntity.ok(
                developerService.updateDeveloper(
                        developerId, requestDTO));
    }
}
