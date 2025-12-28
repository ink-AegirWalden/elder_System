package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Integer notificationId;
    private Integer userId;
    private String title;
    private String content;
    private String notificationType;
    private Integer relatedId;
    private String relatedType;
    private Boolean isRead;
    private LocalDateTime readTime;
    private String priority;
    private LocalDateTime expireTime;
    private LocalDateTime createdAt;
}
