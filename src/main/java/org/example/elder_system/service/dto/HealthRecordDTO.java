package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HealthRecordDTO {
    private Integer recordId;
    private Integer elderId;
    private String bloodType;
    private String allergies;
    private String chronicDiseases;
    private String currentMedications;
    private String medicalHistory;
    private String surgicalHistory;
    private String familyHistory;
    private String livingHabit;
    private String disabilityStatus;
    private String cognitiveStatus;
    private String mobilityStatus;
    private String nutritionStatus;
    private String sleepStatus;
    private String psychologicalStatus;
    private String emergencyContact;
    private String emergencyPhone;
    private String primaryHospital;
    private String primaryDoctor;
    private String doctorPhone;
    private LocalDateTime lastCheckupDate;
    private String lastCheckupResult;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
