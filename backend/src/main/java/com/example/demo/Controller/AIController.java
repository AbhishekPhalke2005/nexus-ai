
package com.example.demo.Controller;

import com.example.demo.service.GeminiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public AIController(GeminiService geminiService) {
        this.geminiService = geminiService;
        this.objectMapper = new ObjectMapper();
    }

    @PostMapping("/analyze")
    public Map<String, String> analyzeComplaint(
            @RequestBody Map<String, String> request) {

        String complaint = request.get("complaint");

        if (complaint == null || complaint.isBlank()) {
            throw new IllegalArgumentException("Complaint cannot be empty");
        }

        String result = geminiService.analyzeComplaint(complaint);

        try {
            JsonNode analysis = objectMapper.readTree(result);

            return Map.of(
                "category", analysis.path("category").asText(),
                "priority", analysis.path("priority").asText(),
                "reason", analysis.path("reason").asText(),
                "suggestedReply", analysis.path("suggestedReply").asText(),
                "modelVersion", "gemini-3.5-flash-lite"
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to process AI analysis", e);
        }
    }
}
