package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notification {
    private Integer notificationId;
    private Integer userId;
    private String title;
    private String content;
    private String notificationType; // 'service', 'order', 'review', 'emergency', 'system', 'payment'
    private Integer relatedId;
    private String relatedType; // 'order', 'request', 'review', 'emergency'
    private Boolean isRead;
    private LocalDateTime readTime;
    private String priority; // 'low', 'medium', 'high', 'urgent'
    private LocalDateTime expireTime;
    private LocalDateTime createdAt;
}