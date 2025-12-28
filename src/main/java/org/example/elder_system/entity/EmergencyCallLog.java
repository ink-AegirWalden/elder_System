package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmergencyCallLog {
    private Integer logId;
    private Integer elderId;
    private String calledPhone;
    private String phoneStatus; // 'success', 'failed', 'no_answer', 'busy'
    private LocalDateTime callTime;
    private LocalDateTime answerTime;
    private Integer callDuration;
    private String callAddress;
    private String deviceId;
    private String emergencyLevel; // 'low', 'medium', 'high'
    private Integer handledBy;
    private String notes;
    private LocalDateTime createdAt;
}