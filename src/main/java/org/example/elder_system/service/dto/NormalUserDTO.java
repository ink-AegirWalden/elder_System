// NormalUserDTO.java（如果需要的话）
package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NormalUserDTO {
    private Integer userId;
    private String username;
    private String email;
    private String phone;
    private String userType;
    private Boolean isActive;
    private String trueName;
    private String gender;
    private LocalDateTime dateOfBirth;
    private String idCard;
    private String address;
    private String emergencyContact;
    private String emergencyPhone;
    private String healthCondition;
    private String specialNeeds;
    private String familyDoctor;
    private String doctorPhone;
    private String insuranceInfo;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}