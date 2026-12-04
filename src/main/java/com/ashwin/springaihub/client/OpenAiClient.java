package com.ashwin.springaihub.client;

import com.ashwin.springaihub.config.OpenAiProperties;
import com.ashwin.springaihub.exception.OpenAiClientException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class OpenAiClient {

    private static final Logger log =
            LoggerFactory.getLogger(OpenAiClient.class);

    private final RestClient restClient;
    private final OpenAiProperties properties;

    public OpenAiClient(RestClient openAiRestClient, OpenAiProperties properties) {
        this.restClient = openAiRestClient;
        this.properties = properties;
    }

    public OpenAiResult generateResponse(String prompt, String requestedModel) {
        String apiKey = properties.apiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new OpenAiClientException(
                    500,
                    "OpenAI API key is not configured. Set the OPENAI_API_KEY environment variable."
            );
        }

        String model = requestedModel == null || requestedModel.isBlank()
                ? properties.model()
                : requestedModel;

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", model);
        requestBody.put("input", prompt);

        try {
            JsonNode response = restClient.post()
                    .uri("/responses")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new OpenAiClientException(502, "OpenAI returned an empty response.");
            }

            String answer = extractOutputText(response);
            if (answer.isBlank()) {
                throw new OpenAiClientException(502, "OpenAI returned no text content.");
            }

            String responseId = response.path("id").asText(null);
            String actualModel = response.path("model").asText(model);
            return new OpenAiResult(actualModel, responseId, answer);

        }  catch (RestClientResponseException exception) {

        log.error(
                "AI provider returned HTTP {}. Response body: {}",
                exception.getStatusCode().value(),
                exception.getResponseBodyAsString()
        );

        throw mapApiError(exception.getStatusCode().value());
    } catch (ResourceAccessException exception) {
            throw new OpenAiClientException(
                    "Could not connect to OpenAI. Check your network connection and try again.",
                    exception
            );
        }
    }

    private String extractOutputText(JsonNode response) {
        StringBuilder text = new StringBuilder();
        JsonNode output = response.path("output");

        if (output.isArray()) {
            for (JsonNode outputItem : output) {
                JsonNode content = outputItem.path("content");
                if (!content.isArray()) {
                    continue;
                }
                for (JsonNode contentItem : content) {
                    String type = contentItem.path("type").asText();
                    if ("output_text".equals(type) || "text".equals(type)) {
                        String value = contentItem.path("text").asText("");
                        if (!value.isBlank()) {
                            if (!text.isEmpty()) {
                                text.append('\n');
                            }
                            text.append(value);
                        }
                    }
                }
            }
        }

        // Keep compatibility with response payloads that expose output_text at the top level.
        if (text.isEmpty()) {
            text.append(response.path("output_text").asText(""));
        }
        return text.toString().trim();
    }

    private OpenAiClientException mapApiError(int statusCode) {
        String message = switch (statusCode) {
            case 400 -> "OpenAI rejected the request. Verify the selected model and request parameters.";
            case 401 -> "OpenAI authentication failed. Verify that OPENAI_API_KEY is valid.";
            case 403 -> "The API key does not have permission to use this model or resource.";
            case 404 -> "The requested OpenAI resource or model was not found.";
            case 429 -> "OpenAI rate limit or quota reached. Check your API usage and billing limits.";
            case 500, 502, 503, 504 -> "OpenAI is temporarily unavailable. Please try again later.";
            default -> "OpenAI request failed with HTTP status " + statusCode + ".";
        };
        return new OpenAiClientException(statusCode, message);
    }

    public record OpenAiResult(String model, String responseId, String text) {
    }
}
