package com.admitease.webhook;

import com.admitease.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook/razorpay")
@RequiredArgsConstructor
public class RazorpayWebhookHandler {

    @Value("${razorpay.webhook.secret:mock_webhook_secret}")
    private String webhookSecret;

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Void> handleWebhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String payload) {
            
        try {
            // Real implementation would verify the webhook signature here
            // using Utils.verifyWebhookSignature(payload, signature, webhookSecret)
            
            JSONObject json = new JSONObject(payload);
            String event = json.optString("event");
            
            if ("payment.captured".equals(event)) {
                JSONObject paymentEntity = json.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");
                String orderId = paymentEntity.optString("order_id");
                String paymentId = paymentEntity.optString("id");
                
                // Real impl would require custom DB update since signature validation requires client UI signature params
                log.info("Payment captured via webhook: Order {}, Payment {}", orderId, paymentId);
            }
            
        } catch (Exception e) {
            log.error("Error processing Razorpay webhook", e);
        }

        return ResponseEntity.ok().build();
    }
}
