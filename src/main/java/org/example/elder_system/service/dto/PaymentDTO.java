package org.example.elder_system.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentDTO {
    private Integer paymentId;
    private Integer orderId;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionNo;
    private Integer payerId;
    private String paymentStatus;
    private LocalDateTime paidAt;
    private BigDecimal refundAmount;
    private LocalDateTime refundTime;
    private String paymentChannel;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
