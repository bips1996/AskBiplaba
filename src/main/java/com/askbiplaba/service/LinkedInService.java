package com.askbiplaba.service;

import com.askbiplaba.dto.response.LinkedInProfileResponse;

import java.io.File;
import java.io.InputStream;

/**
 * Service for processing LinkedIn profile data from JSON files
 */
public interface LinkedInService {
    
    /**
     * Load and parse LinkedIn profile data from a JSON file
     * 
     * @param file JSON file containing LinkedIn profile data
     * @return LinkedInProfileResponse with mapped data
     */
    LinkedInProfileResponse loadProfile(File file);
    
    /**
     * Load and parse LinkedIn profile data from an InputStream
     * 
     * @param inputStream InputStream containing JSON data
     * @return LinkedInProfileResponse with mapped data
     */
    LinkedInProfileResponse loadProfile(InputStream inputStream);
    
    /**
     * Load and parse LinkedIn profile data from a file path
     * 
     * @param filePath Path to JSON file
     * @return LinkedInProfileResponse with mapped data
     */
    LinkedInProfileResponse loadProfile(String filePath);
}
