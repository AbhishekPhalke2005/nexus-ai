
package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;

@Service
public class GeminiService {

    private final RestClient restClient;

    public GeminiService() {
        this.restClient = RestClient.create();
    }

    public String analyzeComplaint(String complaint) {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("Gemini API key is missing");
        }

        String prompt = """
        Analyze the following customer complaint.

        Complaint: %s

        Return ONLY a valid JSON object.
        Do not use Markdown or code fences.

        Use exactly these four fields:
        {
          "category": "Complaint category",
          "priority": "HIGH, MEDIUM, or LOW",
          "reason": "Explain why this priority was selected",
          "suggestedReply": "A polite professional response to the customer"
        }
        """.formatted(complaint);

        Map<String, Object> part = Map.of("text", prompt);

        Map<String, Object> content = Map.of(
                "parts", java.util.List.of(part)
        );

        Map<String, Object> request = Map.of(
                "contents", java.util.List.of(content)
        );

       String response = restClient.post()
        .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent")
        .header("x-goog-api-key", apiKey)
        .body(request)
        .retrieve()
        .body(String.class);

try {
    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode root = objectMapper.readTree(response);

    String aiText = root
        .path("candidates")
        .path(0)
        .path("content")
        .path("parts")
        .path(0)
        .path("text")
        .asText();

try {
    JsonNode analysisJson = objectMapper.readTree(aiText);

    return analysisJson.toString();

} catch (Exception e) {
    throw new RuntimeException("Gemini did not return valid JSON", e);
}

} catch (Exception e) {
    throw new RuntimeException("Failed to process Gemini response", e);
}
    }
}
