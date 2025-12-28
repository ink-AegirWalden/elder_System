package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Medication {
    private Integer medicationId;
    private Integer elderId;
    private String medicationName;
    private String dosage;
    private String frequency;
    private String administrationRoute; // 'oral', 'injection', 'topical', 'other'
    private LocalDate startDate;
    private LocalDate endDate;
    private String prescribingDoctor;
    private String pharmacy;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isActive;
}