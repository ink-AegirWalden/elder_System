package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MedicationDTO {
    private Integer medicationId;
    private Integer elderId;
    private String medicationName;
    private String dosage;
    private String frequency;
    private String administrationRoute;
    private LocalDate startDate;
    private LocalDate endDate;
    private String prescribingDoctor;
    private String pharmacy;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isActive;
}
