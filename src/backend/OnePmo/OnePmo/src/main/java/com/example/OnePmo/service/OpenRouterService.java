package com.example.OnePmo.service;

import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.utils.OpenRouterUtils;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.List;

@Component
public class OpenRouterService {

    private final String apiUrl;
    private static final int TOKEN_LIMIT = 60000;

    private final String apiToken;
    private final OkHttpClient client;
    private final OpenRouterUtils openRouterUtils;
    private final ObjectMapper objectMapper;


    public OpenRouterService(ObjectMapper objectMapper,
                             OpenRouterUtils openRouterUtils,
                             OkHttpClient httpClient, @Value("${openrouter.api.url}") String apiUrl,
                             @Value("${openrouter.api.key}") String apiToken) {

        this.objectMapper = objectMapper;
        this.openRouterUtils = openRouterUtils;
        this.apiUrl = apiUrl;
        this.apiToken = apiToken;
        this.client = httpClient;
    }

    public MeetingSummary generateText(String model, String inputText, double temperature) throws IOException, InterruptedException {
        int tokenCount = openRouterUtils.countTokens(inputText);

        if (tokenCount > TOKEN_LIMIT) {
            // When Token limit reached split the file into multiple API calls
            List<String> chunks = openRouterUtils.splitTextIntoChunks(inputText, TOKEN_LIMIT, tokenCount);
            StringBuilder combinedSummaries = new StringBuilder();

            for (String chunk : chunks) {
                JsonNode partialSummary = callApiForSummary(model, chunk, temperature);
                // Combine into a collection of multiple summaries
                combinedSummaries.append(partialSummary.toString()).append("\n");
            }

            // Get a final summary of the collection
            JsonNode finalSummary = callApiForSummary(model, combinedSummaries.toString(), temperature);
            return objectMapper.treeToValue(finalSummary, MeetingSummary.class);
        } else {
            // Token limit isn't reached, just do a single API call
            JsonNode finalSummary = callApiForSummary(model, inputText, temperature);
            return objectMapper.treeToValue(finalSummary, MeetingSummary.class);
        }
    }

    JsonNode callApiForSummary(String model, String inputText, double temperature) throws IOException, InterruptedException {
        String url = apiUrl + model;
        int maxRetries = 3;
        int retryDelay = 2000;

        // Build JSON body using ObjectMapper
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", model);
        requestBody.put("temperature", temperature);

        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode systemMessage = objectMapper.createObjectNode();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are a helpful summarizer. Your task is to analyze transcribed meeting speech and provide a clear, structured summary.\n\nInstructions:\n- Extract and list the most important topics discussed.\n- Highlight any decisions that were made.\n- List action items assigned, including who is responsible and due dates if mentioned.\n- Present the output in JSON format as follows:\n{\n  \"topicsDiscussed\": [\"...\"],\n  \"decisionsMade\": [\"...\"],\n  \"actionItems\": [\n    {\"task\": \"...\", \"owner\": \"...\", \"dueDate\": \"...\"}\n  ]\n}\n\nBe concise but informative, ignore irrelevant or off-topic conversation and try not to paraphrase.");
        messages.add(systemMessage);

        ObjectNode userMessage = objectMapper.createObjectNode();
        userMessage.put("role", "user");
        userMessage.put("content", "Summarize the following text: " + inputText);
        messages.add(userMessage);

        requestBody.set("messages", messages);
        String jsonBody = objectMapper.writeValueAsString(requestBody);

        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json"));
        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiToken)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        // For loop to allow for multiple requests
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            // Attempt to execute the code
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    // If API call successful extract the needed text
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    JsonNode choices = jsonResponse.get("choices");
                    if (choices != null && choices.isArray() && choices.size() > 0) {
                        String content = choices.get(0).get("message").get("content").asText();
                        // Remove the ```json``` wrapper
                        String cleaned = cleanJsonMarkdown(content);
                        // Ensure the output is correctly formatted
                        if (!cleaned.trim().startsWith("{") && !cleaned.trim().startsWith("[")) {
                            throw new JsonParseException(null, "Expected JSON object but got: " + cleaned);
                        }
                        return objectMapper.readTree(cleaned);
                    } else {
                        throw new IOException("No valid response from model.");
                    }
                } else {
                    if (attempt < maxRetries) {
                        // Increase the delay time for a better success rate
                        Thread.sleep(retryDelay * attempt);
                    } else {
                        throw new IOException("API response unsuccessful after retries.");
                    }
                }
            } catch (SocketTimeoutException | JsonParseException e) {
                if (attempt == maxRetries) {
                    throw new IOException("Request timed out after " + maxRetries + " attempts.", e);
                }
                Thread.sleep(retryDelay * attempt);
            }
        }
        // Just in-case an unknown edge case appears
        throw new IOException("Unknown error caused after " + maxRetries + " attempts.");
    }
    public String cleanJsonMarkdown(String raw) {
        if (raw == null) return "";
        return raw
                .replaceAll("(?s)^.*?```(?:json)?\\s*", "")  // Remove everything before and including ```json or ```
                .replaceAll("```\\s*$", "")                 // Remove trailing ```
                .trim();
    }


}
