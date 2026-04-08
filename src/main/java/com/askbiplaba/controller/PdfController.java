package com.askbiplaba.controller;

import com.askbiplaba.dto.response.PdfExtractionResponse;
import com.askbiplaba.service.PdfTextExtractor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/v1/pdf")
@RequiredArgsConstructor
public class PdfController {

    private final PdfTextExtractor pdfTextExtractor;

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PdfExtractionResponse> extractText(
            @RequestParam("file") MultipartFile file) throws IOException {
        
        log.info("Received PDF file for text extraction: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        if (!file.getContentType().equals("application/pdf")) {
            log.warn("Invalid file type: {}", file.getContentType());
            return ResponseEntity.badRequest().build();
        }

        String extractedText = pdfTextExtractor.extractText(file.getInputStream());
        
        PdfExtractionResponse response = new PdfExtractionResponse(
                file.getOriginalFilename(),
                extractedText,
                extractedText.length()
        );

        log.info("Successfully extracted {} characters from {}", 
                extractedText.length(), file.getOriginalFilename());

        return ResponseEntity.ok(response);
    }
}
