package org.example.elder_system.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ServiceRequestDTO {
    private Integer requestId;
    private Integer elderId;
    private Integer submitId;
    private Integer serviceId;
    private String serviceName;
    private String serviceTag;
    private BigDecimal expectedPrice;
    private BigDecimal expectedDuration;
    private String address;
    private String requirementDetail;
    private String status;
    private LocalDateTime preferredStartTime;
    private LocalDateTime preferredEndTime;
    private String cancelReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
