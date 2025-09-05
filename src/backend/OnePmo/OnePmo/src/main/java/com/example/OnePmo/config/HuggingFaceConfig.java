//package com.example.OnePmo.config;
//
//import com.example.OnePmo.utils.OpenRouterUtils;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.node.ObjectNode;
//import okhttp3.*;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//import java.net.SocketTimeoutException;
//import java.util.List;
//import java.util.concurrent.TimeUnit;
//
//@Component
//public class HuggingFaceConfig {
//
//    private static final String API_URL = "https://api-inference.huggingface.co/models/";
//    private static final int TOKEN_LIMIT = 400;
//    @Value("${huggingface.api.key}")
//    private String API_TOKEN;
//    private final OkHttpClient client;
//    private final OpenRouterUtils huggingFaceUtils;
//    private final ObjectMapper objectMapper;
//
//
//    public HuggingFaceConfig() {
//        this.client = new OkHttpClient.Builder()
//                .connectTimeout(30, TimeUnit.SECONDS)
//                .readTimeout(60, TimeUnit.SECONDS)
//                .writeTimeout(60, TimeUnit.SECONDS)
//                .build();
//        this.objectMapper = new ObjectMapper();
//        this.huggingFaceUtils = new OpenRouterUtils();
//    }
//
//    public String generateText (String model, String inputText, int maxLength, double temperature) throws IOException, InterruptedException {
//        int tokenCount = huggingFaceUtils.countTokens(inputText);
//        System.out.println(tokenCount);
//
//        if (tokenCount > TOKEN_LIMIT) {
//            List<String> chunks = huggingFaceUtils.splitTextIntoChunks(inputText, TOKEN_LIMIT, tokenCount);
//            StringBuilder combinedSummary = new StringBuilder();
//
//            for (String chunk : chunks) {
//                String summary = callApiForSummary(model, chunk, maxLength, temperature);
//                combinedSummary.append(summary).append(" ");
//            }
//
////            String finalSummary = callApiForSummary(model, combinedSummary.toString().trim(), maxLength, temperature);
//            return String.valueOf(combinedSummary);
//        } else {
//            // If input is under the limit
//            return callApiForSummary(model, inputText, maxLength, temperature);
//        }
//    }
//
//    private String callApiForSummary(String model, String inputText, int maxLength, double temperature) throws IOException, InterruptedException {
//        String url = API_URL + model;
//        int maxRetries = 3;
//        int retryDelay = 2000;
//
//        // Build JSON body using ObjectMapper
//        ObjectMapper objectMapper = new ObjectMapper();
//        ObjectNode requestBody = objectMapper.createObjectNode();
//        requestBody.put("inputs", inputText);
//
//        ObjectNode parameters = objectMapper.createObjectNode();
//        parameters.put("max_length", maxLength);
//        parameters.put("temperature", temperature);
//
//        requestBody.set("parameters", parameters);
//        String jsonBody = objectMapper.writeValueAsString(requestBody);
//
//        // Define request
//        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json"));
//        Request request = new Request.Builder()
//                .url(url)
//                .addHeader("Authorization", "Bearer " + API_TOKEN)
//                .addHeader("Content-Type", "application/json")
//                .post(body)
//                .build();
//
//        // For loop to allow for multiple requests
//        for (int attempt = 1; attempt <= maxRetries; attempt++) {
//            try (Response response = client.newCall(request).execute()) {
//                String responseBody = response.body() != null ? response.body().string() : "No response body";
//
//                if (response.isSuccessful()) {
//                    JsonNode jsonResponse = objectMapper.readTree(responseBody);
//
//                    if (jsonResponse.isArray() && jsonResponse.size() > 0) {
//                        JsonNode firstNode = jsonResponse.get(0);
//
//                        // Checks how the LLM returns the output
//                        if (firstNode.has("generated_text")) {
//                            return firstNode.get("generated_text").asText();
//                        } else if (firstNode.has("summary_text")) {
//                            return firstNode.get("summary_text").asText();
//                        } else {
//                            return "Unexpected response format: " + jsonResponse.toString();
//                        }
//                    }
//                    return "Empty response from API";
//                } else {
//                    // Checks can the API call be retried
//                    if (isRetriable(response.code()) && attempt < maxRetries) {
//                        // Try a randomised delay to avoid synchronised retries
//                        int delay = retryDelay * (int) Math.pow(2, attempt - 1) + (int) (Math.random() * 500);
//                        Thread.sleep(delay);
//                    } else {
//                        return "HTTP " + response.code() + ": " + responseBody;
//                    }
//                }
//            } catch (SocketTimeoutException e) {
//                // Request timed out
//                if (attempt == maxRetries) {
//                    return "Request timed out after " + maxRetries + " attempts.";
//                }
//                Thread.sleep(retryDelay * attempt);
//            } catch (IOException e) {
//                if (attempt == maxRetries) {
//                    return "Failed to connect after " + maxRetries + " attempts: " + e.getMessage();
//                }
//                Thread.sleep(retryDelay * attempt);
//            } catch (InterruptedException e) {
//                Thread.currentThread().interrupt();
//                throw new IOException("Retry interrupted", e);
//            }
//        }
//        return "API request failed after " + maxRetries + " attempts.";
//    }
//
//    // Only codes that can be retried
//    private boolean isRetriable(int statusCode) {
//        return statusCode == 500 || statusCode == 502 || statusCode == 503 || statusCode == 504;
//    }
//
//}
