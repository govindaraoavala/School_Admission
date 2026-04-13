package com.admitease.service;

import com.admitease.enums.PaymentStatus;
import com.admitease.exception.ResourceNotFoundException;
import com.admitease.model.AdmissionForm;
import com.admitease.model.Payment;
import com.admitease.repository.AdmissionFormRepository;
import com.admitease.repository.PaymentRepository;
import com.admitease.util.MessageTemplates;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    @Value("${razorpay.key-id:mock_key_id}")
    private String keyId;

    @Value("${razorpay.key-secret:mock_secret}")
    private String keySecret;

    private final PaymentRepository paymentRepository;
    private final AdmissionFormRepository formRepository;
    private final WhatsAppService whatsAppService;

    public Map<String, Object> createOrder(UUID formId, BigDecimal amount) {
        AdmissionForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("AdmissionForm", "id", formId));

        try {
            RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);
            
            JSONObject orderRequest = new JSONObject();
            // Amount in paise (multiply by 100)
            orderRequest.put("amount", amount.multiply(new BigDecimal(100)).intValue());
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", form.getFormToken());

            Order order = razorpay.orders.create(orderRequest);
            String orderId = order.get("id");

            Payment payment = Payment.builder()
                    .form(form)
                    .school(form.getSchool())
                    .lead(form.getLead())
                    .amount(amount)
                    .razorpayOrderId(orderId)
                    .status(PaymentStatus.PENDING)
                    .build();
            paymentRepository.save(payment);

            Map<String, Object> response = new HashMap<>();
            response.put("orderId", orderId);
            response.put("amount", amount);
            response.put("currency", "INR");
            response.put("keyId", keyId);
            return response;
            
        } catch (Exception e) {
            log.error("Razorpay order creation failed", e);
            throw new RuntimeException("Failed to create payment order");
        }
    }

    public void verifyPayment(String orderId, String paymentId, String signature) {
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "orderId", orderId));

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", orderId);
            options.put("razorpay_payment_id", paymentId);
            options.put("razorpay_signature", signature);

            boolean isValid = Utils.verifyPaymentSignature(options, keySecret);

            if (isValid) {
                payment.setStatus(PaymentStatus.PAID);
                payment.setRazorpayPaymentId(paymentId);
                payment.setPaidAt(LocalDateTime.now());
                paymentRepository.save(payment);

                String msg = MessageTemplates.PAYMENT_RECEIPT
                        .replace("{amount}", payment.getAmount().toString())
                        .replace("{schoolName}", payment.getSchool().getName());
                whatsAppService.sendTextMessage(payment.getLead().getPhone(), msg);
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
                throw new RuntimeException("Payment signature verification failed");
            }
        } catch (Exception e) {
            log.error("Payment verification failed", e);
            throw new RuntimeException("Payment verification failed");
        }
    }
    
    public List<Payment> getPayments(UUID schoolId) {
        return paymentRepository.findBySchoolIdOrderByCreatedAtDesc(schoolId);
    }
}
