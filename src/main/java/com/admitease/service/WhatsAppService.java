package com.admitease.service;

import com.admitease.enums.LeadStatus;
import com.admitease.model.Campaign;
import com.admitease.model.Lead;
import com.admitease.model.Message;
import com.admitease.model.School;
import com.admitease.repository.LeadRepository;
import com.admitease.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppService {

    @Value("${whatsapp.api.url:https://graph.facebook.com/v18.0}")
    private String apiUrl;

    @Value("${whatsapp.api.phone-number-id:123456789}")
    private String phoneNumberId;

    @Value("${whatsapp.api.access-token:mock_token_for_now}")
    private String accessToken;

    private final MessageRepository messageRepository;
    private final LeadRepository leadRepository;
    
    // Use @Lazy or constructor injection if avoiding circular dep
    private final AIBotService aiBotService;

    public void sendTemplateMessage(String phone, String templateName, String language, List<String> params) {
        log.info("Sending template message '{}' to {}", templateName, phone);
        // Implementing real WebClient call
        WebClient client = WebClient.builder()
                .baseUrl(apiUrl + "/" + phoneNumberId + "/messages")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
                
        // Mock body
        Map<String, Object> body = new HashMap<>();
        body.put("messaging_product", "whatsapp");
        body.put("to", phone);
        body.put("type", "template");
        
        Map<String, Object> template = new HashMap<>();
        template.put("name", templateName);
        Map<String, String> langMap = new HashMap<>();
        langMap.put("code", language);
        template.put("language", langMap);
        
        body.put("template", template);

        try {
            client.post()
                  .bodyValue(body)
                  .retrieve()
                  .bodyToMono(String.class)
                  .onErrorResume(e -> {
                      log.error("Failed to send template message: " + e.getMessage());
                      return Mono.empty();
                  })
                  .block();
        } catch (Exception e) {
            log.error("Exception in WebClient call", e);
        }
    }

    public void sendTextMessage(String phone, String text) {
        log.info("Sending text message to {}: {}", phone, text);
        
        WebClient client = WebClient.builder()
                .baseUrl(apiUrl + "/" + phoneNumberId + "/messages")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
                
        Map<String, Object> body = new HashMap<>();
        body.put("messaging_product", "whatsapp");
        body.put("to", phone);
        body.put("type", "text");
        
        Map<String, String> textMap = new HashMap<>();
        textMap.put("body", text);
        body.put("text", textMap);

        try {
            client.post()
                  .bodyValue(body)
                  .retrieve()
                  .bodyToMono(String.class)
                  .onErrorResume(e -> {
                      log.error("Failed to send text message: " + e.getMessage());
                      return Mono.empty();
                  })
                  .block();
        } catch (Exception e) {
            log.error("Exception in WebClient call", e);
        }
    }

    public void processIncomingMessage(String phone, String messageText, String schoolId) {
        // Find lead by phone
        Lead lead = leadRepository.findByPhone(phone).orElse(null);
        if (lead == null) {
            log.warn("Incoming message from unknown phone {}. Ignoring.", phone);
            return;
        }

        School school = lead.getSchool();
        
        // Save incoming message
        Message incomingMsg = Message.builder()
                .lead(lead)
                .school(school)
                .direction("INBOUND")
                .content(messageText)
                .status("RECEIVED")
                .build();
        messageRepository.save(incomingMsg);
        
        // Update lead status
        if (lead.getStatus() == LeadStatus.NEW || lead.getStatus() == LeadStatus.COLD) {
            lead.setStatus(LeadStatus.ENGAGED);
            leadRepository.save(lead);
        }

        // Get AI response
        List<Message> history = messageRepository.findByLeadIdOrderBySentAtAsc(lead.getId());
        String botReply = aiBotService.generateReply(messageText, school, lead, history);
        
        // Save bot reply
        Message outgoingMsg = Message.builder()
                .lead(lead)
                .school(school)
                .direction("OUTBOUND")
                .content(botReply)
                .isBotReply(true)
                .status("SENT")
                .build();
        messageRepository.save(outgoingMsg);

        // Send physically
        sendTextMessage(phone, botReply);
    }

    @Async("whatsappTaskExecutor")
    public void sendBulkMessages(List<Lead> leads, Campaign campaign) {
        log.info("Starting bulk broadcast for campaign: {}", campaign.getName());
        
        for (Lead lead : leads) {
            sendTemplateMessage(
                lead.getPhone(), 
                campaign.getWaTemplateName(), 
                campaign.getLanguage(), 
                List.of(lead.getParentName())
            );
            
            try {
                // Rate limit: 50 per minute approx
                Thread.sleep(1200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Bulk broadcast interrupted", e);
                break;
            }
        }
        log.info("Finished bulk broadcast for campaign: {}", campaign.getName());
    }
}
