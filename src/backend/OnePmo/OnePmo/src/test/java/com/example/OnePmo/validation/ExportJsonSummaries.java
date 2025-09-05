package com.example.OnePmo.validation;

import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.service.OpenRouterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@SpringBootTest
public class ExportJsonSummaries {

    @Autowired
    OpenRouterService openRouterService;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    public void exportSummariesToJson() throws IOException, InterruptedException {
//        String model1 = "mistralai/mistral-small-3.1-24b-instruct:free";
//        String model2 = "deepseek/deepseek-chat-v3-0324:free";
//        String model1 = "shisa-ai/shisa-v2-llama3.3-70b:free";
//        String model2 = "google/gemma-3-4b-it:free";
//        String model1 = "meta-llama/llama-4-scout:free";
//        String model2 = "meta-llama/llama-4-maverick:free";
        String model1 = "";
        String model2 = "";

        Path transcriptDir = Paths.get("src/test/resources/transcripts/");
        Path outputDir = Paths.get("test-results/summaries/");
        Files.createDirectories(outputDir);

        List<Path> transcriptFiles = Files.list(transcriptDir)
                .filter(Files::isRegularFile)
                .toList();

        for (Path transcriptFile : transcriptFiles) {
            String text = Files.readString(transcriptFile);
            String transcriptName = transcriptFile.getFileName().toString().replace(".txt", "");

            System.out.println("Model 1 Now Running");
            MeetingSummary summary1 = openRouterService.generateText(model1, text, 0.1);
            Thread.sleep(30000); // wait for rate limit
            System.out.println("Model 2 Now Running");
            MeetingSummary summary2 = openRouterService.generateText(model2, text, 0.1);

            Path file1 = outputDir.resolve("summary_model1_" + transcriptName + ".json");
            Path file2 = outputDir.resolve("summary_model2_" + transcriptName + ".json");

            objectMapper.writeValue(file1.toFile(), summary1);
            objectMapper.writeValue(file2.toFile(), summary2);
        }

        System.out.println("Summaries saved to: " + outputDir);
    }
}
