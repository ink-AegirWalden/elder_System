// NotificationMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Notification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationMapper extends BaseMapper<Notification, Integer> {

    List<Notification> findByUserId(Integer userId);

    List<Notification> findByNotificationType(String notificationType);

    List<Notification> findByReadStatus(Boolean isRead);

    List<Notification> findUnreadByUserId(Integer userId);

    List<Notification> findExpiredNotifications();

    int markAsRead(Integer notificationId);

    int markAllAsRead(Integer userId);

    int deleteExpiredNotifications();
}