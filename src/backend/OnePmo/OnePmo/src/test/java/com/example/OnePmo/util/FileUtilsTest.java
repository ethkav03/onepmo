package com.example.OnePmo.util;

import com.example.OnePmo.utils.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class FileUtilsTest {

    private FileUtils fileUtils;
    private final Path docxDir = Paths.get("src/test/resources/docx/");
    private final Path docxFilePath = docxDir.resolve("TestDocx.docx");

    @BeforeEach
    void setUp() {
        fileUtils = new FileUtils();
    }

    @Test
    void testExtractTextFrom_TxtFile() throws IOException {
        String textContent = "This is a sample text file.";
        MultipartFile txtFile = new MockMultipartFile("test.txt", "test.txt", "text/plain", textContent.getBytes());

        String extractedText = fileUtils.extractTextFromFile(txtFile);
        assertEquals(textContent, extractedText);
    }

    @Test
    void testExtractTextFrom_ExistingDocxFile() throws IOException {
        assertTrue(Files.exists(docxFilePath), "Test DOCX file does not exist in resources");

        try (InputStream inputStream = Files.newInputStream(docxFilePath)) {
            MultipartFile docxFile = new MockMultipartFile("sample.docx", "sample.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", inputStream);

            String extractedText = fileUtils.extractTextFromFile(docxFile);
            assertNotNull(extractedText);
            assertFalse(extractedText.isEmpty(), "Extracted text should not be empty");
            assertEquals(extractedText, "This is a test document to check if the text can be extracted");
        }
    }

    @Test
    void testExtractTextFromFile_Unsupported() {
        MultipartFile unsupportedFile = new MockMultipartFile("test.pdf", "test.pdf", "application/pdf", new byte[0]);

        Exception exception = assertThrows(IOException.class, () -> fileUtils.extractTextFromFile(unsupportedFile));
        assertEquals("Unsupported file format. Only .txt and .docx are supported.", exception.getMessage());
    }

    @Test
    void testExtractTextFromFile_WithInvalidName() {
        MultipartFile invalidFile = new MockMultipartFile("invalid.txt", "", "text/plain", new byte[0]);

        Exception exception = assertThrows(IOException.class, () -> fileUtils.extractTextFromFile(invalidFile));
        assertEquals("Invalid file name", exception.getMessage());
    }
}
