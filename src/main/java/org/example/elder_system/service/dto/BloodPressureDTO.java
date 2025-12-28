package org.example.elder_system.service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BloodPressureDTO {
    private Integer recordId;
    private Integer elderId;
    private BigDecimal systolic;
    private BigDecimal diastolic;
    private Integer heartRate;
    private String measurementPosition;
    private String deviceId;
    private String healthStatus;
    private LocalDateTime measuredAt;
    private String notes;
    private LocalDateTime createdAt;
}
