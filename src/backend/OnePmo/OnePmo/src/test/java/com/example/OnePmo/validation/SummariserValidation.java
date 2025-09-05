package com.example.OnePmo.validation;

import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.service.OpenRouterService;
import org.apache.commons.text.similarity.CosineSimilarity;
import org.apache.commons.text.similarity.JaccardSimilarity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.nio.file.Files.list;

@SpringBootTest
public class SummariserValidation {

    @Autowired
    OpenRouterService openRouterService;

    private Map<CharSequence, Integer> termFrequency(String text) {
        return Arrays.stream(text.split("\\s+"))
                .collect(Collectors.toMap(word -> word, word -> 1, Integer::sum));
    }

    private double calculateCosineSimilarity(String text1, String text2) {
        CosineSimilarity cosineSimilarity = new CosineSimilarity();
        return cosineSimilarity.cosineSimilarity(termFrequency(text1), termFrequency(text2));
    }
    
    private double calculateJaccardSimilarity(String text1, String text2) {
        JaccardSimilarity jaccard = new JaccardSimilarity();
        return jaccard.apply(text1, text2);
    }



    private String flattenSummary(MeetingSummary summary) {
        StringBuilder sb = new StringBuilder();
        if (summary.getTopicsDiscussed() != null)
            sb.append(String.join(" ", summary.getTopicsDiscussed())).append(" ");
        if (summary.getDecisionsMade() != null)
            sb.append(String.join(" ", summary.getDecisionsMade())).append(" ");
        if (summary.getActionItems() != null) {
            for (MeetingSummary.ActionItem item : summary.getActionItems()) {
                sb.append(item.getTask()).append(" ")
                        .append(item.getOwner()).append(" ")
                        .append(item.getDueDate()).append(" ");
            }
        }
        return sb.toString().trim();
    }

    private List<String> normalizeText(List<String> input) {
        return input == null ? List.of() :
                input.stream()
                        .map(s -> s.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim())
                        .sorted()
                        .collect(Collectors.toList());
    }

    private double sectionSimilarity(List<String> section1, List<String> section2) {
        return calculateCosineSimilarity(String.join(" ", normalizeText(section1)), String.join(" ", normalizeText(section2)));
    }

    private double sectionJaccard(List<String> section1, List<String> section2) {
        return calculateJaccardSimilarity(String.join(" ", normalizeText(section1)), String.join(" ", normalizeText(section2)));
    }
    

    private double actionItemFlatten(List<MeetingSummary.ActionItem> items1, List<MeetingSummary.ActionItem> items2, boolean bool) {
        List<String> flat1 = items1 != null ? items1.stream()
                .map(i -> i.getTask() + " " + i.getOwner() + " " + i.getDueDate())
                .collect(Collectors.toList())
                : List.of();

        List<String> flat2 = items2 != null ? items2.stream()
                .map(i -> i.getTask() + " " + i.getOwner() + " " + i.getDueDate())
                .collect(Collectors.toList())
                : List.of();
        
        if (bool) {
            return calculateJaccardSimilarity(String.join(" ", flat1), String.join(" ", flat2));
        }
        return calculateCosineSimilarity(String.join(" ", flat1), String.join(" ", flat2));
    }

    @Test
    public void testModelOutputSimilarity() throws IOException {
        String model1 = "mistralai/mistral-small-3.1-24b-instruct:free";
//        String model1 = "shisa-ai/shisa-v2-llama3.3-70b:free";
        String model2 = "deepseek/deepseek-chat-v3-0324:free";
//        String model2 = "google/gemma-3-4b-it:free";
//        String model2 = "agentica-org/deepcoder-14b-preview:free";
//        String model2 = "qwen/qwen2.5-vl-32b-instruct:free";

        // Add a timestamp and define output directory
        String timestamp = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String outputDir = "test-results/summariser-validation-reports/";
        Files.createDirectories(Paths.get(outputDir)); // Ensure output directory exists

        String filename = outputDir + "summariserValidation-" + timestamp + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Timestamp: " + timestamp + "\n\n");

            // Read all transcript files from the test resources directory
            Path transcriptDir = Paths.get("src/test/resources/transcripts/");
            if (!Files.exists(transcriptDir)) {
                throw new IOException("Transcript directory not found: " + transcriptDir);
            }

            List<Path> transcriptFiles = list(transcriptDir)
                    .filter(Files::isRegularFile)
                    .toList();

            if (transcriptFiles.isEmpty()) {
                writer.write("No transcripts found in " + transcriptDir + "\n");
                System.out.println("No transcripts found. Please add transcript files to " + transcriptDir);
                return;
            }

            for (Path transcriptFile : transcriptFiles) {
                String transcriptText = new String(Files.readAllBytes(transcriptFile));
                String transcriptName = transcriptFile.getFileName().toString();

                MeetingSummary output1 = openRouterService.generateText(model1, transcriptText, 0.1);
                Thread.sleep(30000); // Delay for rate limit
                System.out.println("Model 2 Now Running");
                MeetingSummary output2 = openRouterService.generateText(model2, transcriptText, 0.1);

                String sum1 = flattenSummary(output1);
                String sum2 = flattenSummary(output2);
                double topicCos = sectionSimilarity(output1.getTopicsDiscussed(), output2.getTopicsDiscussed());
                double decisionCos = sectionSimilarity(output1.getDecisionsMade(), output2.getDecisionsMade());
                double actionCos = actionItemFlatten(output1.getActionItems(), output2.getActionItems(), false);

                double topicJac = sectionJaccard(output1.getTopicsDiscussed(), output2.getTopicsDiscussed());
                double decisionJac = sectionJaccard(output1.getDecisionsMade(), output2.getDecisionsMade());
                double actionJac = actionItemFlatten(output1.getActionItems(), output2.getActionItems(), true);

                double avgCosine = (topicCos + decisionCos + actionCos) / 3;
                double avgJaccard = (topicJac + decisionJac + actionJac) / 3;

                writer.write("Transcript: " + transcriptName + "\n");
                writer.write("Model 1: " + model1 + "\n");
                writer.write("Model 2: " + model2 + "\n\n");

                writer.write("Cosine Similarities:\n");
                writer.write("- Topics Discussed: " + topicCos + "\n");
                writer.write("- Decisions Made: " + decisionCos + "\n");
                writer.write("- Action Items: " + actionCos + "\n");
                writer.write("- Average: " + avgCosine + "\n\n");

                writer.write("Jaccard Similarities:\n");
                writer.write("- Topics Discussed: " + topicJac + "\n");
                writer.write("- Decisions Made: " + decisionJac + "\n");
                writer.write("- Action Items: " + actionJac + "\n");
                writer.write("- Average: " + avgJaccard + "\n");

                writer.write("********************************************************\n");
                writer.write(sum1);
                writer.write("\n********************************************************\n");
                writer.write(sum2);
                writer.write("\n------------------------------------------------------\n");
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Model comparison results saved to: " + filename);
    }
}
