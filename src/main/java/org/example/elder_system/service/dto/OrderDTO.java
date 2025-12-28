package org.example.elder_system.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class OrderDTO {
    private Integer orderId;
    private Integer requestId;
    private Integer submitId;
    private Integer elderId;
    private Integer serviceId;
    private Integer staffId;
    private String description;
    private LocalDateTime scheduledStartTime;
    private LocalDateTime scheduledEndTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private BigDecimal allTime;
    private Boolean longdayTag;
    private Integer dayOfWeek;
    private LocalTime dayStartTime;
    private LocalTime dayEndTime;
    private BigDecimal unitPrice;
    private BigDecimal totalMoney;
    private BigDecimal nowMoney;
    private String finishStatus;
    private BigDecimal discountRate;
    private BigDecimal finalAmount;
    private String paymentStatus;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updatedAt;
    private String address;
}
