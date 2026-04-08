package com.askbiplaba.service;

import java.io.File;
import java.io.InputStream;

public interface PdfTextExtractor {

    /**
     * Extract text content from a PDF file.
     *
     * @param file the PDF file to extract text from
     * @return the extracted text content
     */
    String extractText(File file);

    /**
     * Extract text content from a PDF input stream.
     *
     * @param inputStream the PDF input stream
     * @return the extracted text content
     */
    String extractText(InputStream inputStream);

    /**
     * Extract text content from a PDF file path.
     *
     * @param filePath the path to the PDF file
     * @return the extracted text content
     */
    String extractText(String filePath);
}
