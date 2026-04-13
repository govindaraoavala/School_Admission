package com.admitease.controller;

import com.admitease.model.Payment;
import com.admitease.service.PaymentService;
import com.admitease.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createOrder(
            @RequestParam("formId") UUID formId,
            @RequestParam("amount") BigDecimal amount) {
            
        Map<String, Object> orderDetails = paymentService.createOrder(formId, amount);
        return ResponseEntity.ok(ApiResponse.success(orderDetails, "Order created successfully"));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyPayment(
            @RequestParam("orderId") String orderId,
            @RequestParam("paymentId") String paymentId,
            @RequestParam("signature") String signature) {
            
        paymentService.verifyPayment(orderId, paymentId, signature);
        return ResponseEntity.ok(ApiResponse.success("Payment verified successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Payment>>> getPayments(@RequestParam("schoolId") UUID schoolId) {
        List<Payment> payments = paymentService.getPayments(schoolId);
        return ResponseEntity.ok(ApiResponse.success(payments, "Payments fetched successfully"));
    }
}
