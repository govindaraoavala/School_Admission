package com.admitease.webhook;

import com.admitease.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook/whatsapp")
@RequiredArgsConstructor
public class WhatsAppWebhookHandler {

    @Value("${whatsapp.api.webhook-verify-token:admitease_verify_123}")
    private String verifyToken;

    private final WhatsAppService whatsAppService;

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
            
        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            log.info("Webhook verified successfully");
            return ResponseEntity.ok(challenge);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PostMapping
    public ResponseEntity<Void> receiveMessage(@RequestBody String payload) {
        try {
            JSONObject json = new JSONObject(payload);
            JSONArray entry = json.optJSONArray("entry");
            
            if (entry != null && entry.length() > 0) {
                JSONArray changes = entry.getJSONObject(0).optJSONArray("changes");
                
                if (changes != null && changes.length() > 0) {
                    JSONObject value = changes.getJSONObject(0).optJSONObject("value");
                    JSONArray messages = value.optJSONArray("messages");
                    
                    if (messages != null && messages.length() > 0) {
                        JSONObject message = messages.getJSONObject(0);
                        String from = message.optString("from");
                        
                        JSONObject textObj = message.optJSONObject("text");
                        if (textObj != null) {
                            String body = textObj.optString("body");
                            // Pass mock null school id for now or derive it
                            whatsAppService.processIncomingMessage(from, body, null);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error processing WhatsApp webhook payload", e);
        }
        
        // Always return 200 OK
        return ResponseEntity.ok().build();
    }
}
