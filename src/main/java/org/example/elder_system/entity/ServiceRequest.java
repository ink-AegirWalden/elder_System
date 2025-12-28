package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class ServiceRequest {
    private Integer requestId;
    private Integer submitId;
    private Integer elderId;
    private Integer serviceId;
    private String requestType; // 'long_term', 'short_term', 'emergency'
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean longdayTag;
    private Integer dayOfWeek; // 1-7
    private LocalTime dayStartTime;
    private LocalTime dayEndTime;
    private BigDecimal expectedDuration;
    private String status; // 'pending', 'accepted', 'in_progress', 'completed', 'cancelled', 'timeout'
    private String priority; // 'low', 'medium', 'high'
    private Integer assignedStaffId;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    private String cancelReason;
    private LocalDateTime updatedAt;
    private String address;
}