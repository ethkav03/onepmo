package com.example.OnePmo.util;

import com.example.OnePmo.utils.OpenRouterUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OpenRouterUtilsTest {

    private OpenRouterUtils openRouterUtils;
    private final Path transcriptDir = Paths.get("src/test/resources/transcripts/");
    private final Path txtFilePath = transcriptDir.resolve("Transcript 1.txt");

    @BeforeEach
    void setUp() {
        openRouterUtils = new OpenRouterUtils();
    }

    @Test
    void testCountTokens() {
        assertEquals(5, openRouterUtils.countTokens("This is a test sentence."));
        assertEquals(0, openRouterUtils.countTokens(""));
        assertEquals(0, openRouterUtils.countTokens(null));
        assertEquals(3, openRouterUtils.countTokens("Hello   world! How"));
    }

    @Test
    void testSplitIntoSentences() {
        String text = "Hello world! How are you? This is a test.";
        List<String> sentences = openRouterUtils.splitIntoSentences(text);
        assertEquals(3, sentences.size());
        assertEquals("Hello world!", sentences.get(0));
        assertEquals("How are you?", sentences.get(1));
        assertEquals("This is a test.", sentences.get(2));

        String text2 = "This is a test. This is a T.L.A. test. Now with a Dr. in it.";
        List<String> sentences2 = openRouterUtils.splitIntoSentences(text2);
        assertEquals(3, sentences2.size());
        assertEquals("This is a test.", sentences2.get(0));
        assertEquals("This is a T.L.A. test.", sentences2.get(1));
        assertEquals("Now with a Dr. in it.", sentences2.get(2));
    }

    @Test
    void testSplitTextIntoChunks_UnderLimit() {
        int MaxChunkSize = 5;
        int FileSize = 15;
        String text = "This is a long text. It should be split into multiple chunks. Each chunk should be of reasonable size.";
        List<String> chunks = openRouterUtils.splitTextIntoChunks(text, MaxChunkSize, FileSize);

        assertFalse(chunks.isEmpty());
        assertTrue(chunks.size() == 1); // Ensure only 1 chunk is created
    }

    @Test
    void testSplitTextIntoChunks_OverLimit() throws IOException {
        int MaxChunkSize = 800;
        assertTrue(Files.exists(txtFilePath), "Test transcript file does not exist in resources");

        String text = Files.readString(txtFilePath);
        int fileTokenSize = openRouterUtils.countTokens(text);


        List<String> chunks = openRouterUtils.splitTextIntoChunks(text, MaxChunkSize, fileTokenSize);

        assertFalse(chunks.isEmpty());
        assertTrue(chunks.size() == 2);
        assertTrue(openRouterUtils.countTokens(chunks.get(0)) == 668); // Token sizes should remain the same
        assertTrue(openRouterUtils.countTokens(chunks.get(1)) == 654);
    }

    @Test
    void splitTextIntoChunks_OverLimitAndUnderMax() throws IOException {
        int MaxChunkSize = 1321;
        assertTrue(Files.exists(txtFilePath), "Test transcript file does not exist in resources");

        String text = Files.readString(txtFilePath);
        int fileTokenSize = openRouterUtils.countTokens(text);

        List<String> chunks = openRouterUtils.splitTextIntoChunks(text, MaxChunkSize, fileTokenSize);

        assertFalse(chunks.isEmpty());
        assertTrue(chunks.size() == 1);
    }
}
