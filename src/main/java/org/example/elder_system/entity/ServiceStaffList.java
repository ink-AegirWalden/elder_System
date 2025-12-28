package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ServiceStaffList {
    private Integer serviceId;
    private Integer staffId;
    private String proficiencyLevel; // 'beginner', 'intermediate', 'advanced', 'expert'
    private LocalDate certificationDate;
    private Integer yearsExperience;
    private Boolean isPrimary;
    private String availabilityStatus; // 'available', 'limited', 'unavailable'
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}