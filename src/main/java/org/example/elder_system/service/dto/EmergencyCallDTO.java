package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmergencyCallDTO {
    private Integer logId;
    private Integer elderId;
    private String calledPhone;
    private String phoneStatus;
    private LocalDateTime callTime;
    private LocalDateTime answerTime;
    private Integer callDuration;
    private String callAddress;
    private String deviceId;
    private String emergencyLevel;
    private Integer handledBy;
    private String notes;
    private LocalDateTime createdAt;
}
