package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.PaymentService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.PaymentDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<CommonDTO> createPayment(@RequestBody PaymentDTO paymentDTO) {
        return ResponseEntity.ok(paymentService.createPayment(paymentDTO));
    }

    @PostMapping("/{paymentId}/process")
    public ResponseEntity<CommonDTO> processPayment(@PathVariable Integer paymentId,
                                                    @RequestParam(required = false) String transactionNo) {
        return ResponseEntity.ok(paymentService.processPayment(paymentId, transactionNo));
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<CommonDTO> refundPayment(@PathVariable Integer paymentId,
                                                   @RequestParam BigDecimal amount,
                                                   @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(paymentService.refundPayment(paymentId, amount, reason));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<CommonDTO> getPayment(@PathVariable Integer paymentId) {
        return ResponseEntity.ok(paymentService.getPayment(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PageDTO<PaymentDTO>> getOrderPayments(@PathVariable Integer orderId,
                                                                @RequestParam(defaultValue = "1") Integer pageNum,
                                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(paymentService.getOrderPayments(orderId, pageNum, pageSize));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageDTO<PaymentDTO>> getUserPayments(@PathVariable Integer userId,
                                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(paymentService.getUserPayments(userId, pageNum, pageSize));
    }

    @GetMapping("/statistics")
    public ResponseEntity<CommonDTO> getPaymentStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(paymentService.getPaymentStatistics(startTime, endTime));
    }

    @GetMapping("/order/{orderId}/total-paid")
    public ResponseEntity<CommonDTO> getOrderTotalPaid(@PathVariable Integer orderId) {
        return ResponseEntity.ok(CommonDTO.success(paymentService.getOrderTotalPaid(orderId)));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<PaymentDTO>> getPendingPayments() {
        return ResponseEntity.ok(paymentService.getPendingPayments());
    }

    @GetMapping("/verify")
    public ResponseEntity<CommonDTO> verifyPayment(@RequestParam String transactionNo) {
        return ResponseEntity.ok(paymentService.verifyPayment(transactionNo));
    }
}
