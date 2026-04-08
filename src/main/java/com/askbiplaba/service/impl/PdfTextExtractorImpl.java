package com.askbiplaba.service.impl;

import com.askbiplaba.exception.PdfProcessingException;
import com.askbiplaba.service.PdfTextExtractor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
public class PdfTextExtractorImpl implements PdfTextExtractor {

    private static final String CLEAN_WHITESPACE_REGEX = "\\s+";

    @Override
    public String extractText(File file) {
        if (file == null || !file.exists()) {
            throw new PdfProcessingException("PDF file does not exist or is null");
        }

        if (!file.canRead()) {
            throw new PdfProcessingException("PDF file is not readable: " + file.getAbsolutePath());
        }

        try (PDDocument document = Loader.loadPDF(file)) {
            return extractTextFromDocument(document, file.getName());
        } catch (IOException e) {
            log.error("Error loading PDF file: {}", file.getAbsolutePath(), e);
            throw new PdfProcessingException("Failed to load PDF file: " + file.getName(), e);
        }
    }

    @Override
    public String extractText(InputStream inputStream) {
        if (inputStream == null) {
            throw new PdfProcessingException("PDF input stream cannot be null");
        }

        try {
            byte[] pdfBytes = inputStream.readAllBytes();
            try (PDDocument document = Loader.loadPDF(pdfBytes)) {
                return extractTextFromDocument(document, "input stream");
            }
        } catch (IOException e) {
            log.error("Error loading PDF from input stream", e);
            throw new PdfProcessingException("Failed to load PDF from input stream", e);
        }
    }

    @Override
    public String extractText(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new PdfProcessingException("PDF file path cannot be null or empty");
        }

        return extractText(new File(filePath));
    }

    /**
     * Extract text from a PDDocument and clean it.
     *
     * @param document the PDF document
     * @param source   the source name for logging
     * @return cleaned extracted text
     */
    private String extractTextFromDocument(PDDocument document, String source) {
        if (document.getNumberOfPages() == 0) {
            log.warn("PDF document has no pages: {}", source);
            return "";
        }

        try {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            
            String rawText = stripper.getText(document);
            String cleanedText = cleanExtractedText(rawText);
            
            log.info("Successfully extracted {} characters from {} (pages: {})",
                    cleanedText.length(), source, document.getNumberOfPages());
            
            return cleanedText;
        } catch (IOException e) {
            log.error("Error extracting text from PDF: {}", source, e);
            throw new PdfProcessingException("Failed to extract text from PDF: " + source, e);
        }
    }

    /**
     * Clean extracted text by normalizing whitespace and removing excessive line breaks.
     *
     * @param rawText the raw extracted text
     * @return cleaned text
     */
    private String cleanExtractedText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        // Replace multiple spaces with single space
        String cleaned = rawText.replaceAll(CLEAN_WHITESPACE_REGEX, " ");
        
        // Trim and normalize line breaks (max 2 consecutive newlines)
        cleaned = cleaned.replaceAll("\\n{3,}", "\n\n");
        
        return cleaned.trim();
    }
}
