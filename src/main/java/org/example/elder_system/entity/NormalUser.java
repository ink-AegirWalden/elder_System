package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class NormalUser {
    private Integer nuserId;
    private Integer userId;
    private String trueName;
    private Integer familyId;
    private String address;
    private String callPreference; // 'emergency1', 'emergency2', 'emergency3'
    private String emergencyContact1;
    private String emergencyContact2;
    private String emergencyContact3;
    private LocalDate birthDate;
    private String gender; // 'male', 'female', 'other'
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}