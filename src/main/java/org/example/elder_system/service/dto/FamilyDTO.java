package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FamilyDTO {
    private Integer id;
    private Integer elderId;
    private Integer memberId;
    private String relationship;
    private String contactPhone;
    private String contactAddress;
    private Boolean isPrimary;
    private String trueName;
    private String email;
    private LocalDateTime createdAt;
    private String notes;


}
