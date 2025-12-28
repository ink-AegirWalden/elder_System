package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Staff {
    private Integer staffId;
    private Integer userId;
    private String fullName;
    private String idCard;
    private String status; // 'free', 'busy', 'off_duty', 'on_leave'
    private BigDecimal rating;
    private Integer ratingCount;
    private String credentialPicture;
    private String specialties;
    private Integer experienceYears;
    private BigDecimal hourlyRate;
    private Boolean isCertified;
    private LocalDate certificationDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}