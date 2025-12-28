package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Family {
    private Integer familyId;
    private Integer elderId;
    private Integer memberId;
    private String relationship; // 'child', 'spouse', 'relative', 'friend', 'guardian'
    private Boolean isPrimary;
    private Boolean canManageHealth;
    private Boolean canRequestService;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}