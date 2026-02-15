package in.orcas.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GroqAIService {

    @Value("${groq.api.key}")
    private String apiKey;

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.1-8b-instant";

    public String analyzeEmail(String subject, String content) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            ObjectMapper objectMapper = new ObjectMapper();

            String systemPrompt = "You are an email classifier. Classify emails as either TECHNICAL or FINANCIAL. " +
                    "TECHNICAL: IT issues, software bugs, server problems, technical support, hardware issues. " +
                    "FINANCIAL: Invoices, payments, billing, refunds, financial reports, accounting. " +
                    "Respond with ONLY the word TECHNICAL or FINANCIAL, nothing else.";

            String userPrompt = "Subject: " + subject + "\n\nContent: " + content;

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", MODEL);
            requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
            ));
            requestBody.put("temperature", 0.1);
            requestBody.put("max_tokens", 10);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                GROQ_API_URL,
                HttpMethod.POST,
                request,
                String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            String classification = root.path("choices").get(0)
                    .path("message").path("content").asText().trim().toUpperCase();

            if (classification.contains("TECHNICAL")) {
                return "TECHNICAL";
            } else if (classification.contains("FINANCIAL")) {
                return "FINANCIAL";
            } else {
                System.err.println("Unexpected AI response: " + classification);
                return "TECHNICAL";
            }

        } catch (Exception e) {
            System.err.println("Groq AI Error: " + e.getMessage());
            e.printStackTrace();
            return "TECHNICAL";
        }
    }
}