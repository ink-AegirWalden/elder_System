package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BloodPressure {
    private Integer bloodId;
    private Integer elderId;
    private BigDecimal systolicPressure;
    private BigDecimal diastolicPressure;
    private Integer heartRate;
    private LocalDateTime measurementTime;
    private String measurementLocation; // 'home', 'hospital', 'community', 'other'
    private String deviceType;
    private String remarks;
    private Integer recordedBy;
    private LocalDateTime createdAt;
}