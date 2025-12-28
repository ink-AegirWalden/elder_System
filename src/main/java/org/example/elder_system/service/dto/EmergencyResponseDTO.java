package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmergencyResponseDTO {
    private Integer responseId;
    private Integer logId;
    private Integer staffId;
    private Integer elderId;
    private String staffStatus;
    private String elderStatus;
    private Boolean finishStatus;
    private LocalDateTime dispatchTime;
    private LocalDateTime arrivalTime;
    private LocalDateTime completionTime;
    private String callAddress;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
