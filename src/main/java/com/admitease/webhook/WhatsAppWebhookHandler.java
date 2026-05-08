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

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Slf4j
@RestController
@RequestMapping("/webhook/whatsapp")
@RequiredArgsConstructor
public class WhatsAppWebhookHandler {

    @Value("${whatsapp.api.webhook-verify-token}")
    private String verifyToken;

    @Value("${whatsapp.api.app-secret}")
    private String appSecret;

    private final WhatsAppService whatsAppService;

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            log.info("WhatsApp webhook verified successfully");
            return ResponseEntity.ok(challenge);
        } else {
            log.warn("WhatsApp webhook verification failed — token mismatch");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PostMapping
    public ResponseEntity<Void> receiveMessage(
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestBody String payload) {

        if (!isSignatureValid(signature, payload)) {
            log.warn("WhatsApp webhook POST rejected — invalid or missing X-Hub-Signature-256");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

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
                            whatsAppService.processIncomingMessage(from, body, null);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error processing WhatsApp webhook payload", e);
        }

        return ResponseEntity.ok().build();
    }

    private boolean isSignatureValid(String signatureHeader, String payload) {
        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String computed = "sha256=" + bytesToHex(hash);
            return MessageDigest.isEqual(computed.getBytes(StandardCharsets.UTF_8),
                    signatureHeader.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("HMAC verification error", e);
            return false;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
