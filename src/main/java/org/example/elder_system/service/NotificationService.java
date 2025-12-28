package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.NotificationDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface NotificationService {

    CommonDTO createNotification(NotificationDTO notificationDTO);
    CommonDTO markAsRead(Integer notificationId);
    CommonDTO markAllAsRead(Integer userId);
    CommonDTO deleteNotification(Integer notificationId);
    PageDTO<NotificationDTO> getUserNotifications(Integer userId, Integer pageNum, Integer pageSize);
    List<NotificationDTO> getUnreadNotifications(Integer userId);
    CommonDTO getNotificationCount(Integer userId);
    CommonDTO sendOrderNotification(Integer orderId, String type);
    CommonDTO sendEmergencyNotification(Integer emergencyId);
    CommonDTO sendServiceRequestNotification(Integer requestId);
    CommonDTO cleanupExpiredNotifications();
}