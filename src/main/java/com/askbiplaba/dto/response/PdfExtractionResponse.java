package com.askbiplaba.dto.response;

public record PdfExtractionResponse(
        String filename,
        String extractedText,
        int characterCount
) {}
