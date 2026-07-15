package com.codereview.service;

import com.codereview.dto.ReviewDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiReviewService {

    @Value("${groq.api.key}")
    private String groqApiKey;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final int MAX_PATCH_CHARS = 12000;

    private final RestTemplate restTemplate = new RestTemplate();

    public String analyzeDiff(String prTitle, List<ReviewDTO.FileChange> files) {
        StringBuilder diffText = new StringBuilder();
        int used = 0;
        for (ReviewDTO.FileChange file : files) {
            String patch = file.getPatch();
            if (patch == null || patch.isBlank()) continue;

            String section = "\n--- File: " + file.getFileName() + " ---\n" + patch + "\n";
            if (used + section.length() > MAX_PATCH_CHARS) break;

            diffText.append(section);
            used += section.length();
        }

        String prompt = String.format(
            "You are reviewing a GitHub pull request titled \"%s\".\n" +
            "Analyze the following code diff and identify:\n" +
            "1. Potential bugs or logic errors\n" +
            "2. Code style or readability issues\n" +
            "3. Missing test coverage for the changes\n\n" +
            "Diff:\n%s\n\n" +
            "Return ONLY a numbered list of specific, actionable issues. " +
            "Each item should mention the file name if relevant. " +
            "Keep each issue to 1-2 sentences. If no issues are found, say so plainly.",
            prTitle, diffText.length() > 0 ? diffText.toString() : "(no diff content available)");

        return callGroqApi(prompt);
    }

    public String generateSummary(String prTitle, List<ReviewDTO.FileChange> files) {
        StringBuilder fileList = new StringBuilder();
        for (ReviewDTO.FileChange file : files) {
            fileList.append(String.format("- %s (+%d/-%d)\n",
                file.getFileName(), file.getAdditions(), file.getDeletions()));
        }

        String prompt = String.format(
            "Summarize this pull request titled \"%s\" in 2-3 sentences based on the files changed:\n%s\n" +
            "Focus on what the change likely accomplishes. Be concise.",
            prTitle, fileList);

        return callGroqApi(prompt);
    }

    private String callGroqApi(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama-3.3-70b-versatile");
            requestBody.put("messages", List.of(message));
            requestBody.put("max_tokens", 1200);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(GROQ_URL, entity, Map.class);

            if (response.getBody() != null) {
                List choices = (List) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map choice = (Map) choices.get(0);
                    Map messageResponse = (Map) choice.get("message");
                    return (String) messageResponse.get("content");
                }
            }
            return "No response from AI";
        } catch (Exception e) {
            return "AI analysis unavailable: " + e.getMessage();
        }
    }
}