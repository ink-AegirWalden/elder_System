package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.NotificationService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.NotificationDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<CommonDTO> createNotification(@RequestBody NotificationDTO notificationDTO) {
        return ResponseEntity.ok(notificationService.createNotification(notificationDTO));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<CommonDTO> markAsRead(@PathVariable Integer notificationId) {
        return ResponseEntity.ok(notificationService.markAsRead(notificationId));
    }

    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<CommonDTO> markAllAsRead(@PathVariable Integer userId) {
        return ResponseEntity.ok(notificationService.markAllAsRead(userId));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<CommonDTO> deleteNotification(@PathVariable Integer notificationId) {
        return ResponseEntity.ok(notificationService.deleteNotification(notificationId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageDTO<NotificationDTO>> getUserNotifications(@PathVariable Integer userId,
                                                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(notificationService.getUserNotifications(userId, pageNum, pageSize));
    }

    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(@PathVariable Integer userId) {
        return ResponseEntity.ok(notificationService.getUnreadNotifications(userId));
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<CommonDTO> getNotificationCount(@PathVariable Integer userId) {
        return ResponseEntity.ok(notificationService.getNotificationCount(userId));
    }

    @PostMapping("/order/{orderId}")
    public ResponseEntity<CommonDTO> sendOrderNotification(@PathVariable Integer orderId,
                                                           @RequestParam String type) {
        return ResponseEntity.ok(notificationService.sendOrderNotification(orderId, type));
    }

    @PostMapping("/emergency/{emergencyId}")
    public ResponseEntity<CommonDTO> sendEmergencyNotification(@PathVariable Integer emergencyId) {
        return ResponseEntity.ok(notificationService.sendEmergencyNotification(emergencyId));
    }

    @PostMapping("/service-request/{requestId}")
    public ResponseEntity<CommonDTO> sendServiceRequestNotification(@PathVariable Integer requestId) {
        return ResponseEntity.ok(notificationService.sendServiceRequestNotification(requestId));
    }

    @DeleteMapping("/cleanup")
    public ResponseEntity<CommonDTO> cleanupExpiredNotifications() {
        return ResponseEntity.ok(notificationService.cleanupExpiredNotifications());
    }
}
