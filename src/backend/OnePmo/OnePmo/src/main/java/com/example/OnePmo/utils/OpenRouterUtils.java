package com.example.OnePmo.utils;

import org.springframework.stereotype.Component;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class OpenRouterUtils {
    private final int AVERAGE_SENTENCE_SIZE = 15;

    public int countTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        String[] words = text.split("\\s+"); // Split by spaces, tabs and newlines
        return words.length;
    }

    // https://stackoverflow.com/questions/2687012/split-string-into-sentences
    public List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        // Use breakIterator to recognise valid sentences
        BreakIterator iterator = BreakIterator.getSentenceInstance(Locale.ENGLISH);
        iterator.setText(text);
        int start = iterator.first();
        for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
            sentences.add(text.substring(start, end).trim());
        }
        return sentences;
    }

    public List<String> splitTextIntoChunks(String text, int maxChunkSize, int totalTokens) {
        int sizeOfChunks;
        List<String> sentences = splitIntoSentences(text);
        // Divide sentences out equally to help maintain context
        if (totalTokens > maxChunkSize + AVERAGE_SENTENCE_SIZE) {
            int amountOfChunks = (int) Math.ceil((double) totalTokens / maxChunkSize);
            // Add space for an extra to prevent a chunk of just one sentence
            sizeOfChunks = (int) Math.ceil((double) totalTokens / amountOfChunks) + AVERAGE_SENTENCE_SIZE;
        } else {
            sizeOfChunks = maxChunkSize + AVERAGE_SENTENCE_SIZE;
        }

        List<String> chunks = new ArrayList<>();
        StringBuilder currentChunk = new StringBuilder();
        int currentTokenCount = 0;

        for (String sentence : sentences) {
            int sentenceTokenCount = countTokens(sentence);
            if (currentTokenCount + sentenceTokenCount > sizeOfChunks && !currentChunk.isEmpty()) {
                // Start a new chunk when size limit is exceeded
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder();
                currentTokenCount = 0;
            }
            currentChunk.append(sentence).append(" ");
            currentTokenCount += sentenceTokenCount;
        }

        if (!currentChunk.isEmpty()) chunks.add(currentChunk.toString().trim());

        return chunks;
    }
}
