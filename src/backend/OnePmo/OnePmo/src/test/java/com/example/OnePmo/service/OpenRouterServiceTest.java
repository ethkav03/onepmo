package com.example.OnePmo.service;

import com.example.OnePmo.model.entity.MeetingSummary;
import com.example.OnePmo.utils.OpenRouterUtils;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OpenRouterServiceTest {

    @InjectMocks
    private OpenRouterService openRouterService;

    @Mock
    private OpenRouterUtils openRouterUtils;
    @Mock
    private OkHttpClient httpClient;
    @Mock
    private Call mockCall;
    @Mock
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        openRouterService = spy(new OpenRouterService(
                objectMapper,
                openRouterUtils,
                httpClient,
                "https://mock.api",
                "fake-token"
        ));
    }

    private Response createMockResponse(String bodyContent) {
        return new Response.Builder()
                .code(200)
                .message("OK")
                .request(new Request.Builder().url("https://mockapi.com/").build())
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(bodyContent, MediaType.get("application/json")))
                .build();
    }

    @Test
    void testGenerateText_TokenCountBelowLimitCallsApiOnce() throws Exception {
        String model = "test-model";
        String input = "short meeting text";
        double temp = 0.3;
        int tokenCount = 100;

        String json = """
        {
          "topicsDiscussed": ["Test"],
          "decisionsMade": [],
          "actionItems": []
        }
        """;
        JsonNode finalSummary = new ObjectMapper().readTree(json);
        MeetingSummary expected = new MeetingSummary();

        when(openRouterUtils.countTokens(input)).thenReturn(tokenCount);
        doReturn(finalSummary).when(openRouterService).callApiForSummary(eq(model), eq(input), eq(temp));
        when(objectMapper.treeToValue(eq(finalSummary), eq(MeetingSummary.class))).thenReturn(expected);

        MeetingSummary result = openRouterService.generateText(model, input, temp);

        assertEquals(expected, result);
        verify(openRouterUtils).countTokens(input);
        verify(openRouterService,times(1)).callApiForSummary(model, input, temp);
    }

    @Test
    void testGenerateText_TokenCountBelowLimitCallsApiOnce_BoundryMinusOne() throws Exception {
        String model = "test-model";
        String input = "short meeting text";
        double temp = 0.3;
        int tokenCount = 59999;

        String json = """
        {
          "topicsDiscussed": ["Test"],
          "decisionsMade": [],
          "actionItems": []
        }
        """;
        JsonNode finalSummary = new ObjectMapper().readTree(json);
        MeetingSummary expected = new MeetingSummary();

        when(openRouterUtils.countTokens(input)).thenReturn(tokenCount);
        doReturn(finalSummary).when(openRouterService).callApiForSummary(eq(model), eq(input), eq(temp));
        when(objectMapper.treeToValue(eq(finalSummary), eq(MeetingSummary.class))).thenReturn(expected);

        MeetingSummary result = openRouterService.generateText(model, input, temp);

        assertEquals(expected, result);
        verify(openRouterUtils).countTokens(input);
        verify(openRouterService,times(1)).callApiForSummary(model, input, temp);
    }

    @Test
    void testGenerateText_TokenCountBelowLimitCallsApiOnce_Boundry() throws Exception {
        String model = "test-model";
        String input = "short meeting text";
        double temp = 0.3;
        int tokenCount = 60000;

        String json = """
        {
          "topicsDiscussed": ["Test"],
          "decisionsMade": [],
          "actionItems": []
        }
        """;
        JsonNode finalSummary = new ObjectMapper().readTree(json);
        MeetingSummary expected = new MeetingSummary();

        when(openRouterUtils.countTokens(input)).thenReturn(tokenCount);
        doReturn(finalSummary).when(openRouterService).callApiForSummary(eq(model), eq(input), eq(temp));
        when(objectMapper.treeToValue(eq(finalSummary), eq(MeetingSummary.class))).thenReturn(expected);

        MeetingSummary result = openRouterService.generateText(model, input, temp);

        assertEquals(expected, result);
        verify(openRouterUtils).countTokens(input);
        verify(openRouterService,times(1)).callApiForSummary(model, input, temp);
    }

    @Test
    void testGenerateText_TokenCountExceedsLimitSplitsAndCombinesSummaries_BoundryPlusOne() throws Exception {
        String model = "test-model";
        String longText = "long meeting text...";
        double temp = 0.3;
        int tokenCount = 60001;

        List<String> chunks = Arrays.asList("chunk1", "chunk2");
        JsonNode partial1 = mock(JsonNode.class);
        JsonNode partial2 = mock(JsonNode.class);
        JsonNode finalSummary = mock(JsonNode.class);
        MeetingSummary expected = new MeetingSummary();

        when(openRouterUtils.countTokens(longText)).thenReturn(tokenCount);
        when(openRouterUtils.splitTextIntoChunks(longText, 60000, tokenCount)).thenReturn(chunks);

        doReturn(partial1).when(openRouterService).callApiForSummary(eq(model), eq("chunk1"), eq(temp));
        doReturn(partial2).when(openRouterService).callApiForSummary(eq(model), eq("chunk2"), eq(temp));
        doReturn(finalSummary).when(openRouterService).callApiForSummary(eq(model), anyString(), eq(temp));

        when(objectMapper.treeToValue(eq(finalSummary), eq(MeetingSummary.class))).thenReturn(expected);

        MeetingSummary result = openRouterService.generateText(model, longText, temp);

        assertEquals(expected, result);
        verify(openRouterUtils).splitTextIntoChunks(longText, 60000, tokenCount);
    }

    @Test
    void testGenerateText_TokenCountExceedsLimitSplitsAndCombinesSummaries_BoundryPlusTwo() throws Exception {
        String model = "test-model";
        String longText = "long meeting text...";
        double temp = 0.3;
        int tokenCount = 60002;

        List<String> chunks = Arrays.asList("chunk1", "chunk2");
        JsonNode partial1 = mock(JsonNode.class);
        JsonNode partial2 = mock(JsonNode.class);
        JsonNode finalSummary = mock(JsonNode.class);
        MeetingSummary expected = new MeetingSummary();

        when(openRouterUtils.countTokens(longText)).thenReturn(tokenCount);
        when(openRouterUtils.splitTextIntoChunks(longText, 60000, tokenCount)).thenReturn(chunks);

        doReturn(partial1).when(openRouterService).callApiForSummary(eq(model), eq("chunk1"), eq(temp));
        doReturn(partial2).when(openRouterService).callApiForSummary(eq(model), eq("chunk2"), eq(temp));
        doReturn(finalSummary).when(openRouterService).callApiForSummary(eq(model), anyString(), eq(temp));

        when(objectMapper.treeToValue(eq(finalSummary), eq(MeetingSummary.class))).thenReturn(expected);

        MeetingSummary result = openRouterService.generateText(model, longText, temp);

        assertEquals(expected, result);
        verify(openRouterUtils).splitTextIntoChunks(longText, 60000, tokenCount);
    }

    @Test
    void testCleanJsonMarkdown() {
        String input = "```json\n{\"key\": \"value\"}\n```";
        String expected = "{\"key\": \"value\"}";
        String actual = openRouterService.cleanJsonMarkdown(input);
        assertEquals(expected, actual);
    }

    @Test
    void testCallApiForSummary() throws Exception {
        String responseBody = """
        {
          "choices": [
            {
              "message": {
                "content": "{\\\"topicsDiscussed\\\":[\\\"Mocked\\\"],\\\"decisionsMade\\\":[]}" 
              }
            }
          ]
        }
        """;

        Response response = new Response.Builder()
                .code(200)
                .message("OK")
                .request(new Request.Builder().url("https://mock.com/").build())
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(responseBody, MediaType.get("application/json")))
                .build();

        when(httpClient.newCall(any(Request.class))).thenReturn(mockCall);
        when(mockCall.execute()).thenReturn(response);

        JsonNode result = openRouterService.callApiForSummary("gpt", "test input", 0.3);

        assertNotNull(result);
        assertTrue(result.has("topicsDiscussed"));
    }

    @Test
    void testCallApiForSummary_invalidResponse_throwsIOException() throws Exception {
        String responseBody = "{\"no_choices\": true}";

        Response response = new Response.Builder()
                .code(200)
                .message("OK")
                .request(new Request.Builder().url("https://mock.com/").build())
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(responseBody, MediaType.get("application/json")))
                .build();

        when(httpClient.newCall(any(Request.class))).thenReturn(mockCall);
        when(mockCall.execute()).thenReturn(response);

        assertThrows(IOException.class, () -> {
            openRouterService.callApiForSummary("gpt", "test", 0.5);
        });
    }

    @Test
    void testCallApiForSummary_FailsThreeTimes() throws Exception {
        Response response = new Response.Builder()
                .code(500)
                .message("Server Error")
                .request(new Request.Builder().url("https://mock.com/").build())
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create("{}", MediaType.get("application/json")))
                .build();

        when(httpClient.newCall(any(Request.class))).thenReturn(mockCall);
        when(mockCall.execute()).thenReturn(response);

        assertThrows(IOException.class, () -> {
            openRouterService.callApiForSummary("gpt", "retry this", 0.9);
        });

        verify(mockCall, times(3)).execute();
    }

    @Test
    void testCallApiForSummary_SocketTimeout() throws Exception {
        when(httpClient.newCall(any(Request.class))).thenReturn(mockCall);
        when(mockCall.execute()).thenThrow(new SocketTimeoutException("Timeout"));

        assertThrows(IOException.class, () -> {
            openRouterService.callApiForSummary("model", "input", 0.5);
        });

        verify(mockCall, times(3)).execute();
    }

    @Test
    void testCallApiForSummary_JsonParseException() throws Exception {
        String apiResponse = """
        {
          "choices": [
            {
              "message": {
                "content": "not valid JSON"
              }
            }
          ]
        }""";

        Response response = new Response.Builder()
                .code(200)
                .message("OK")
                .request(new Request.Builder().url("https://mockapi.com/").build())
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(apiResponse, MediaType.get("application/json")))
                .build();

        when(httpClient.newCall(any(Request.class))).thenReturn(mockCall);
        when(mockCall.execute())
                .thenReturn(createMockResponse(apiResponse))
                .thenReturn(createMockResponse(apiResponse))
                .thenReturn(createMockResponse(apiResponse));

        // Execute and expect IOException wrapping JsonParseException
        IOException exception = assertThrows(IOException.class, () -> {
            openRouterService.callApiForSummary("model", "bad input", 0.7);
        });

        assertTrue(exception.getCause() instanceof JsonParseException);
    }
}