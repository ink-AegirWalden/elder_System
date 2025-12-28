package org.example.elder_system.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StaffDTO {
    private Integer staffId;
    private Integer userId;
    private String fullName;
    private String gender;
    private LocalDate birthDate;
    private String idCard;
    private String phone;
    private String email;
    private String address;
    private String emergencyContact;
    private String emergencyPhone;
    private String hireDate;
    private String department;
    private String position;
    private String status;
    private String certification;
    private String proficiencyLevel;
    private BigDecimal rating;
    private Integer totalOrders;
    private Integer completedOrders;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
