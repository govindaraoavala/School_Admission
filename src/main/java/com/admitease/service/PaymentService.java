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
import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import com.admitease.dto.PaymentsDataResponse;
import com.admitease.dto.PaymentDTO;
import com.admitease.dto.MonthlyCollection;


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

    public Map<String, Object> createOrder(UUID formId) {
        AdmissionForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("AdmissionForm", "id", formId));

        BigDecimal amount = form.getSchool().getApplicationFee();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Application fee is not configured for this school");
        }

        try {
            RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);

            JSONObject orderRequest = new JSONObject();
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

    public PaymentsDataResponse getPaymentsData(UUID schoolId, String method, String status, String dateFrom, String dateTo) {
        List<Payment> allPayments = getPayments(schoolId);

        final BigDecimal[] totals = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO}; // [0]=total, [1]=thisMonth, [2]=pending, [3]=refunded

        YearMonth currentMonth = YearMonth.now();
        Map<String, BigDecimal> monthlyAgg = new HashMap<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM");

        List<PaymentDTO> filteredTransactions = allPayments.stream().map(payment -> {
            // Aggregate metrics
            if (payment.getStatus() == PaymentStatus.PAID) {
                totals[0] = totals[0].add(payment.getAmount());
                if (YearMonth.from(payment.getCreatedAt()).equals(currentMonth)) {
                    totals[1] = totals[1].add(payment.getAmount());
                }
                String monthName = payment.getCreatedAt().format(monthFormatter);
                monthlyAgg.put(monthName, monthlyAgg.getOrDefault(monthName, BigDecimal.ZERO).add(payment.getAmount()));
            } else if (payment.getStatus() == PaymentStatus.PENDING) {
                totals[2] = totals[2].add(payment.getAmount());
            } else if (payment.getStatus() == PaymentStatus.REFUNDED) {
                totals[3] = totals[3].add(payment.getAmount());
            }

            return PaymentDTO.builder()
                    .id(payment.getId())
                    .studentName(payment.getLead() != null ? payment.getLead().getChildName() : "Unknown")
                    .parentPhone(payment.getLead() != null ? payment.getLead().getPhone() : "")
                    .amount(payment.getAmount())
                    .amountFormatted("₹" + payment.getAmount())
                    .method(payment.getPaymentMethod() != null ? payment.getPaymentMethod() : "UPI")
                    .date(payment.getCreatedAt().toLocalDate().toString())
                    .status(payment.getStatus())
                    .build();
        }).filter(dto -> {
            boolean match = true;
            if (method != null && !method.isEmpty() && !method.equals("All Methods")) {
                match = match && dto.getMethod().equalsIgnoreCase(method);
            }
            if (status != null && !status.isEmpty() && !status.equals("All Status")) {
                match = match && dto.getStatus().name().equalsIgnoreCase(status);
            }
            if (dateFrom != null && !dateFrom.isEmpty()) {
                match = match && dto.getDate().compareTo(dateFrom) >= 0;
            }
            if (dateTo != null && !dateTo.isEmpty()) {
                match = match && dto.getDate().compareTo(dateTo) <= 0;
            }
            return match;
        }).collect(Collectors.toList());

        List<MonthlyCollection> monthlyData = monthlyAgg.entrySet().stream()
                .map(e -> MonthlyCollection.builder().month(e.getKey()).amount(e.getValue()).build())
                .collect(Collectors.toList());

        return PaymentsDataResponse.builder()
                .transactions(filteredTransactions)
                .totalCollected(totals[0])
                .thisMonth(totals[1])
                .pending(totals[2])
                .refunded(totals[3])
                .monthlyData(monthlyData)
                .build();
    }

    public void handleWebhookCapture(String orderId, String paymentId) {
        paymentRepository.findByRazorpayOrderId(orderId).ifPresent(payment -> {
            if (payment.getStatus() != PaymentStatus.PAID) {
                payment.setStatus(PaymentStatus.PAID);
                payment.setRazorpayPaymentId(paymentId);
                payment.setPaidAt(LocalDateTime.now());
                paymentRepository.save(payment);
                log.info("Webhook: payment marked PAID — orderId={}, paymentId={}", orderId, paymentId);
            }
        });
    }
}
