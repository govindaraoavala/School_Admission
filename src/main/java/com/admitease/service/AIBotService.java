package com.admitease.service;

import com.admitease.model.Lead;
import com.admitease.model.Message;
import com.admitease.model.School;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIBotService {

    @Value("${claude.api.url:https://api.anthropic.com/v1/messages}")
    private String apiUrl;

    @Value("${claude.api.key:mock_key}")
    private String apiKey;

    @Value("${claude.api.model:claude-3-opus-20240229}")
    private String model;

    @Value("${claude.api.max-tokens:300}")
    private int maxTokens;

    public String generateReply(String parentMessage, School school, Lead lead, List<Message> history) {
        log.info("Generating AI reply for lead {}", lead.getId());

        String systemPrompt = String.format(
            "You are an admission assistant for %s. " +
            "School info: board=%s, city=%s, fees=%s, facilities=%s. " +
            "Rules: Answer in same language parent uses. " +
            "Keep reply under 3 sentences. " +
            "Guide interested parents to fill admission form. " +
            "Never make up information.",
            school.getName(), school.getBoard(), school.getCity(), 
            school.getFeeStructure(), school.getFacilities()
        );

        WebClient client = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("x-api-key", apiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("max_tokens", maxTokens);
        body.put("system", systemPrompt);

        List<Map<String, String>> messagesArray = new ArrayList<>();
        
        // Add conversation history
        for (Message m : history) {
            Map<String, String> msg = new HashMap<>();
            msg.put("role", m.getDirection().equals("INBOUND") ? "user" : "assistant");
            msg.put("content", m.getContent());
            messagesArray.add(msg);
        }
        
        // Add current message if not empty (sometimes history already contains it depending on order of operations, checking to avoid dupes)
        if (history.isEmpty() || !history.get(history.size()-1).getContent().equals(parentMessage)) {
            Map<String, String> currentMsg = new HashMap<>();
            currentMsg.put("role", "user");
            currentMsg.put("content", parentMessage);
            messagesArray.add(currentMsg);
        }

        body.put("messages", messagesArray);

        try {
            // Very simplified parsing for Anthropic response format
            Map response = client.post()
                  .bodyValue(body)
                  .retrieve()
                  .bodyToMono(Map.class)
                  .onErrorResume(e -> {
                      log.error("Failed to generate AI reply: " + e.getMessage());
                      return Mono.empty();
                  })
                  .block();
                  
            if (response != null && response.containsKey("content")) {
                List<Map<String, Object>> contentList = (List<Map<String, Object>>) response.get("content");
                if (!contentList.isEmpty()) {
                     return (String) contentList.get(0).get("text");
                }
            }
        } catch (Exception e) {
            log.error("Exception in Anthropic WebClient call", e);
        }
        
        return "Thank you for reaching out. An admission counselor will contact you shortly.";
    }
}
