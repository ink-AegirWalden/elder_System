package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HealthRecord {
    private Integer healthId;
    private Integer elderId;
    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bmi; // 计算字段，只读
    private String bloodType; // 'A', 'B', 'AB', 'O', 'unknown'
    private String allergies;
    private String specialNeeds;
    private String chronicDiseases;
    private String recentSurgery;
    private String disabilityLevel; // 'none', 'mild', 'moderate', 'severe'
    private String visionStatus; // 'normal', 'poor', 'blind'
    private String hearingStatus; // 'normal', 'poor', 'deaf'
    private String mobilityStatus; // 'independent', 'assistive', 'dependent'
    private LocalDate lastCheckupDate;
    private LocalDate nextCheckupDate;
    private String primaryDoctor;
    private String hospital;
    private String emergencyInstructions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}