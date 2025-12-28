package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Payment {
    private Integer paymentId;
    private Integer orderId;
    private BigDecimal amount;
    private String paymentMethod; // 'wechat', 'alipay', 'bank_transfer', 'cash', 'card'
    private String transactionNo;
    private Integer payerId;
    private String paymentStatus; // 'pending', 'success', 'failed', 'refunded'
    private LocalDateTime paidAt;
    private BigDecimal refundAmount;
    private LocalDateTime refundTime;
    private String paymentChannel;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}