package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Administrator {
    private Integer administratorId;
    private Integer userId;
    private String department;
    private String roleLevel; // 'super', 'normal'
    private LocalDateTime createdAt;
}