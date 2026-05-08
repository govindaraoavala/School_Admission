package com.admitease.controller;

import com.admitease.dto.PaymentsDataResponse;
import com.admitease.model.Payment;
import com.admitease.service.PaymentService;
import com.admitease.util.ApiResponse;
import com.admitease.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
            Authentication auth) {
        Map<String, Object> orderDetails = paymentService.createOrder(formId);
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
    public ResponseEntity<ApiResponse<PaymentsDataResponse>> getPayments(
            @RequestParam("schoolId") UUID schoolId,
            @RequestParam(value = "method", required = false) String method,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "dateFrom", required = false) String dateFrom,
            @RequestParam(value = "dateTo", required = false) String dateTo,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        PaymentsDataResponse paymentsData = paymentService.getPaymentsData(validatedSchoolId, method, status, dateFrom, dateTo);
        return ResponseEntity.ok(ApiResponse.success(paymentsData, "Payments fetched successfully"));
    }
}
