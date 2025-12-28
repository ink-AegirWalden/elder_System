package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.PaymentDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public interface PaymentService {

    CommonDTO createPayment(PaymentDTO paymentDTO);
    CommonDTO processPayment(Integer paymentId, String transactionNo);
    CommonDTO refundPayment(Integer paymentId, BigDecimal amount, String reason);
    CommonDTO getPayment(Integer paymentId);
    PageDTO<PaymentDTO> getOrderPayments(Integer orderId, Integer pageNum, Integer pageSize);
    PageDTO<PaymentDTO> getUserPayments(Integer userId, Integer pageNum, Integer pageSize);
    CommonDTO getPaymentStatistics(LocalDateTime startTime, LocalDateTime endTime);
    BigDecimal getOrderTotalPaid(Integer orderId);
    List<PaymentDTO> getPendingPayments();
    CommonDTO verifyPayment(String transactionNo);
}