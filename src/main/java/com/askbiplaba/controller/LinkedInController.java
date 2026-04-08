package com.askbiplaba.controller;

import com.askbiplaba.dto.response.LinkedInProfileResponse;
import com.askbiplaba.service.LinkedInService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/linkedin")
@RequiredArgsConstructor
public class LinkedInController {

    private final LinkedInService linkedInService;

    /**
     * Upload and process LinkedIn profile JSON file
     * 
     * @param file JSON file containing LinkedIn profile data
     * @return LinkedInProfileResponse with mapped profile data
     */
    @PostMapping("/upload")
    public ResponseEntity<LinkedInProfileResponse> uploadProfile(
            @RequestParam("file") MultipartFile file) {
        
        log.info("Received LinkedIn profile upload request: {}", file.getOriginalFilename());
        
        try {
            LinkedInProfileResponse profile = linkedInService.loadProfile(file.getInputStream());
            log.info("Successfully processed LinkedIn profile for: {}", profile.name());
            return ResponseEntity.ok(profile);
            
        } catch (Exception e) {
            log.error("Failed to process LinkedIn profile upload", e);
            throw new RuntimeException("Failed to process LinkedIn profile: " + e.getMessage(), e);
        }
    }
}
