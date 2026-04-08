package com.askbiplaba.service;

import com.askbiplaba.exception.PdfProcessingException;
import com.askbiplaba.service.impl.PdfTextExtractorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PdfTextExtractorTest {

    private PdfTextExtractorImpl pdfTextExtractor;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        pdfTextExtractor = new PdfTextExtractorImpl();
    }

    @Test
    void extractText_withNullFile_shouldThrowException() {
        File nullFile = null;
        
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText(nullFile)
        );
        
        assertTrue(exception.getMessage().contains("does not exist or is null"));
    }

    @Test
    void extractText_withNonExistentFile_shouldThrowException() {
        File nonExistentFile = new File(tempDir.toFile(), "nonexistent.pdf");
        
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText(nonExistentFile)
        );
        
        assertTrue(exception.getMessage().contains("does not exist or is null"));
    }

    @Test
    void extractText_withNullInputStream_shouldThrowException() {
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText((ByteArrayInputStream) null)
        );
        
        assertTrue(exception.getMessage().contains("cannot be null"));
    }

    @Test
    void extractText_withNullFilePath_shouldThrowException() {
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText((String) null)
        );
        
        assertTrue(exception.getMessage().contains("cannot be null or empty"));
    }

    @Test
    void extractText_withEmptyFilePath_shouldThrowException() {
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText("")
        );
        
        assertTrue(exception.getMessage().contains("cannot be null or empty"));
    }

    @Test
    void extractText_withInvalidPdfBytes_shouldThrowException() throws IOException {
        ByteArrayInputStream invalidPdf = new ByteArrayInputStream("not a pdf".getBytes());
        
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText(invalidPdf)
        );
        
        assertTrue(exception.getMessage().contains("Failed to load PDF"));
    }

    @Test
    void extractText_withInvalidPdfFile_shouldThrowException() throws IOException {
        File invalidPdfFile = tempDir.resolve("invalid.pdf").toFile();
        try (FileOutputStream fos = new FileOutputStream(invalidPdfFile)) {
            fos.write("not a pdf".getBytes());
        }
        
        PdfProcessingException exception = assertThrows(
                PdfProcessingException.class,
                () -> pdfTextExtractor.extractText(invalidPdfFile)
        );
        
        assertTrue(exception.getMessage().contains("Failed to load PDF"));
    }
}
