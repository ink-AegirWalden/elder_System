package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmergencyCallStaff {
    private Integer responseId;
    private Integer logId;
    private Integer staffId;
    private Integer elderId;
    private String staffStatus; // 'dispatched', 'arrived', 'on_the_way', 'not_dispatched', 'completed'
    private String elderStatus; // 'low', 'medium', 'high', 'critical'
    private Boolean finishStatus;
    private LocalDateTime dispatchTime;
    private LocalDateTime arrivalTime;
    private LocalDateTime completionTime;
    private String callAddress;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}