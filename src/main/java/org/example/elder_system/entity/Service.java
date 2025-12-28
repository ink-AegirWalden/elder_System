package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Service {
    private Integer serviceId;
    private String serviceName;
    private String serviceTag; // 'life', 'medical', 'entertainment', 'education', 'other'
    private String description;
    private BigDecimal basePrice;
    private BigDecimal minDuration;
    private BigDecimal maxDuration;
    private String requirements;
    private String serviceProcedure;
    private String precautions;
    private Boolean isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}