package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StaffSchedule {
    private Integer scheduleId;
    private Integer staffId;
    private Integer serviceId;
    private LocalDateTime busyTimeStart;
    private LocalDateTime busyTimeEnd;
    private String status; // 'busy', 'leave', 'training', 'meeting'
    private String scheduleType; // 'work', 'service', 'unavailable'
    private String description;
    private Boolean isRecurring;
    private String recurringPattern; // 'daily', 'weekly', 'monthly'
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}