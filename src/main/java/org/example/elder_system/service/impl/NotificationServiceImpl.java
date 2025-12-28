package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.*;
import org.example.elder_system.mapper.*;
import org.example.elder_system.service.NotificationService;
import org.example.elder_system.service.dto.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final EmergencyCallLogMapper emergencyCallLogMapper;
    private final ServiceRequestMapper serviceRequestMapper;

    @Override
    @Transactional
    public CommonDTO createNotification(NotificationDTO notificationDTO) {
        // 参数验证
        if (notificationDTO.getUserId() == null || notificationDTO.getUserId() <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        if (!StringUtils.hasText(notificationDTO.getTitle())) {
            return CommonDTO.error("通知标题不能为空");
        }

        if (!StringUtils.hasText(notificationDTO.getContent())) {
            return CommonDTO.error("通知内容不能为空");
        }

        // 验证用户是否存在
        Optional<User> userOpt = userMapper.findById(notificationDTO.getUserId());
        if (!userOpt.isPresent()) {
            return CommonDTO.error(404, "用户不存在");
        }

        // 创建通知实体
        Notification notification = new Notification();
        BeanUtils.copyProperties(notificationDTO, notification);

        // 设置默认值
        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(LocalDateTime.now());
        }

        if (notification.getIsRead() == null) {
            notification.setIsRead(false);
        }

        // 设置默认通知类型
        if (!StringUtils.hasText(notification.getNotificationType())) {
            notification.setNotificationType("system");
        }

        // 设置默认优先级
        if (!StringUtils.hasText(notification.getPriority())) {
            // 根据通知类型设置默认优先级
            String defaultPriority = getDefaultPriority(notification.getNotificationType());
            notification.setPriority(defaultPriority);
        }

        // 设置过期时间（默认根据优先级）
        if (notification.getExpireTime() == null) {
            int expireDays = getExpireDaysByPriority(notification.getPriority());
            notification.setExpireTime(LocalDateTime.now().plusDays(expireDays));
        }

        // 保存通知
        int result = notificationMapper.insert(notification);
        if (result > 0) {
            notificationDTO.setNotificationId(notification.getNotificationId());
            return CommonDTO.success("通知创建成功", notificationDTO);
        } else {
            return CommonDTO.error("通知创建失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO markAsRead(Integer notificationId) {
        // 参数验证
        if (notificationId == null || notificationId <= 0) {
            return CommonDTO.error("通知ID不能为空且必须大于0");
        }

        // 验证通知是否存在
        Optional<Notification> notificationOpt = notificationMapper.findById(notificationId);
        if (!notificationOpt.isPresent()) {
            return CommonDTO.error(404, "通知不存在");
        }

        Notification notification = notificationOpt.get();

        // 检查是否已读
        if (Boolean.TRUE.equals(notification.getIsRead())) {
            return CommonDTO.error("通知已标记为已读");
        }

        // 标记为已读
        int result = notificationMapper.markAsRead(notificationId);
        if (result > 0) {
            // 更新实体状态
            notification.setIsRead(true);
            notification.setReadTime(LocalDateTime.now());

            Map<String, Object> response = new HashMap<>();
            response.put("notificationId", notificationId);
            response.put("isRead", true);
            response.put("readTime", notification.getReadTime());

            return CommonDTO.success("通知已标记为已读", response);
        } else {
            return CommonDTO.error("标记通知为已读失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO markAllAsRead(Integer userId) {
        // 参数验证
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 验证用户是否存在
        Optional<User> userOpt = userMapper.findById(userId);
        if (!userOpt.isPresent()) {
            return CommonDTO.error(404, "用户不存在");
        }

        // 标记所有未读通知为已读
        int result = notificationMapper.markAllAsRead(userId);
        if (result >= 0) {
            Map<String, Object> response = new HashMap<>();
            response.put("userId", userId);
            response.put("markedCount", result);
            response.put("markedTime", LocalDateTime.now());

            return CommonDTO.success(String.format("已标记%d条通知为已读", result), response);
        } else {
            return CommonDTO.error("标记所有通知为已读失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO deleteNotification(Integer notificationId) {
        // 参数验证
        if (notificationId == null || notificationId <= 0) {
            return CommonDTO.error("通知ID不能为空且必须大于0");
        }

        // 验证通知是否存在
        Optional<Notification> notificationOpt = notificationMapper.findById(notificationId);
        if (!notificationOpt.isPresent()) {
            return CommonDTO.error(404, "通知不存在");
        }

        // 删除通知
        int result = notificationMapper.delete(notificationId);
        if (result > 0) {
            return CommonDTO.success("通知删除成功", null);
        } else {
            return CommonDTO.error("通知删除失败");
        }
    }

    @Override
    public PageDTO<NotificationDTO> getUserNotifications(Integer userId, Integer pageNum, Integer pageSize) {
        // 参数验证
        if (userId == null || userId <= 0) {
            return new PageDTO<>(1, 10, 0L, new ArrayList<>());
        }

        // 设置默认值
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 获取用户所有通知
        List<Notification> allNotifications = notificationMapper.findByUserId(userId);

        // 按创建时间倒序排序
        allNotifications.sort((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()));

        // 计算分页
        int total = allNotifications.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        int startIndex = Math.min(offset, total);
        int endIndex = Math.min(startIndex + pageSize, total);

        // 获取分页数据
        List<NotificationDTO> pageList;
        if (startIndex < total) {
            pageList = allNotifications.subList(startIndex, endIndex).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } else {
            pageList = new ArrayList<>();
        }

        return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
    }

    @Override
    public List<NotificationDTO> getUnreadNotifications(Integer userId) {
        if (userId == null || userId <= 0) {
            return new ArrayList<>();
        }

        List<Notification> unreadNotifications = notificationMapper.findUnreadByUserId(userId);

        // 按优先级和创建时间排序（紧急通知在前）
        return unreadNotifications.stream()
                .sorted((n1, n2) -> {
                    // 首先按优先级排序
                    int priorityCompare = getPriorityWeight(n2.getPriority()) - getPriorityWeight(n1.getPriority());
                    if (priorityCompare != 0) {
                        return priorityCompare;
                    }
                    // 然后按创建时间倒序
                    return n2.getCreatedAt().compareTo(n1.getCreatedAt());
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CommonDTO getNotificationCount(Integer userId) {
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 获取用户所有通知
        List<Notification> allNotifications = notificationMapper.findByUserId(userId);

        // 统计未读数量
        long unreadCount = allNotifications.stream()
                .filter(notification -> Boolean.FALSE.equals(notification.getIsRead()))
                .count();

        // 按优先级统计未读数量
        Map<String, Long> unreadByPriority = allNotifications.stream()
                .filter(n -> Boolean.FALSE.equals(n.getIsRead()))
                .collect(Collectors.groupingBy(
                        Notification::getPriority,
                        Collectors.counting()
                ));

        Map<String, Object> stats = new HashMap<>();
        stats.put("userId", userId);
        stats.put("totalCount", allNotifications.size());
        stats.put("unreadCount", unreadCount);
        stats.put("readCount", allNotifications.size() - unreadCount);
        stats.put("unreadByPriority", unreadByPriority);

        return CommonDTO.success("获取通知统计成功", stats);
    }

    @Override
    @Transactional
    public CommonDTO sendOrderNotification(Integer orderId, String type) {
        // 参数验证
        if (orderId == null || orderId <= 0) {
            return CommonDTO.error("订单ID不能为空且必须大于0");
        }

        if (!StringUtils.hasText(type)) {
            type = "order";
        }

        // 获取订单信息
        Optional<Order> orderOpt = orderMapper.findById(orderId);
        if (!orderOpt.isPresent()) {
            return CommonDTO.error(404, "订单不存在");
        }

        Order order = orderOpt.get();

        // 获取相关人员
        List<Integer> userIds = new ArrayList<>();
        if (order.getElderId() != null) {
            userIds.add(order.getElderId());
        }
        if (order.getStaffId() != null) {
            userIds.add(order.getStaffId());
        }
        if (order.getSubmitId() != null) {
            userIds.add(order.getSubmitId());
        }

        if (userIds.isEmpty()) {
            return CommonDTO.error("订单无相关人员");
        }

        // 根据订单状态生成通知内容
        String title = "";
        String content = "";
        String priority = "medium";

        switch (order.getFinishStatus().toLowerCase()) {
            case "pending":
                title = "新订单待处理";
                content = String.format("订单 %d 已创建，请及时处理", orderId);
                priority = "high";
                break;
            case "in_progress":
                title = "订单进行中";
                content = String.format("订单 %d 正在进行中", orderId);
                priority = "medium";
                break;
            case "completed":
                title = "订单完成通知";
                content = String.format("订单 %d 已完成，感谢您的使用", orderId);
                priority = "low";
                break;
            case "cancelled":
                title = "订单已取消";
                content = String.format("订单 %d 已取消", orderId);
                priority = "low";
                break;
            default:
                title = "订单状态更新";
                content = String.format("订单 %d 状态已更新为：%s", orderId, order.getFinishStatus());
        }

        // 支付状态相关通知
        if ("unpaid".equals(order.getPaymentStatus())) {
            title = "待支付提醒";
            content = String.format("订单 %d 待支付，请及时完成支付", orderId);
            priority = "high";
        } else if ("paid".equals(order.getPaymentStatus())) {
            title = "支付成功通知";
            content = String.format("订单 %d 支付成功", orderId);
            priority = "medium";
        }

        // 发送通知给所有相关人员
        int successCount = 0;
        int failedCount = 0;

        for (Integer userId : userIds) {
            try {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setNotificationType("order");
                notification.setTitle(title);
                notification.setContent(content);
                notification.setRelatedId(orderId);
                notification.setRelatedType("order");
                notification.setPriority(priority);
                notification.setIsRead(false);
                notification.setCreatedAt(LocalDateTime.now());
                notification.setExpireTime(LocalDateTime.now().plusDays(getExpireDaysByPriority(priority)));

                int result = notificationMapper.insert(notification);
                if (result > 0) {
                    successCount++;
                } else {
                    failedCount++;
                    log.error("发送订单通知失败: userId={}, orderId={}", userId, orderId);
                }
            } catch (Exception e) {
                failedCount++;
                log.error("发送订单通知异常: userId={}, orderId={}", userId, orderId, e);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("type", type);
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        result.put("totalRecipients", userIds.size());

        return CommonDTO.success(String.format("订单通知发送完成，成功：%d，失败：%d", successCount, failedCount), result);
    }

    @Override
    @Transactional
    public CommonDTO sendEmergencyNotification(Integer emergencyId) {
        // 参数验证
        if (emergencyId == null || emergencyId <= 0) {
            return CommonDTO.error("紧急呼叫ID不能为空且必须大于0");
        }

        // 获取紧急呼叫信息
        Optional<EmergencyCallLog> emergencyOpt = emergencyCallLogMapper.findById(emergencyId);
        if (!emergencyOpt.isPresent()) {
            return CommonDTO.error(404, "紧急呼叫记录不存在");
        }

        EmergencyCallLog emergency = emergencyOpt.get();

        // 确定通知接收人
        List<Integer> userIds = new ArrayList<>();

        // 老人本人
        if (emergency.getElderId() != null) {
            userIds.add(emergency.getElderId());
        }

        // 处理人员
        if (emergency.getHandledBy() != null) {
            userIds.add(emergency.getHandledBy());
        }

        // 根据紧急程度决定是否通知管理员
        if ("high".equals(emergency.getEmergencyLevel()) || "critical".equals(emergency.getEmergencyLevel())) {
            // 获取所有管理员用户
            List<User> admins = userMapper.findByUserType("admin");
            admins.stream()
                    .map(User::getUserId)
                    .forEach(userIds::add);
        }

        if (userIds.isEmpty()) {
            return CommonDTO.error("紧急呼叫无相关人员");
        }

        // 生成通知内容
        String title = "紧急呼叫通知";
        StringBuilder content = new StringBuilder();
        content.append(String.format("紧急呼叫编号：%d\n", emergencyId));
        content.append(String.format("老人ID：%d\n", emergency.getElderId()));

        if (StringUtils.hasText(emergency.getCallAddress())) {
            content.append(String.format("呼叫位置：%s\n", emergency.getCallAddress()));
        }

        content.append(String.format("紧急程度：%s\n", getEmergencyLevelText(emergency.getEmergencyLevel())));
        content.append(String.format("呼叫时间：%s", emergency.getCallTime()));

        // 设置优先级
        String priority = "urgent";
        if ("critical".equals(emergency.getEmergencyLevel())) {
            priority = "urgent";
        } else if ("high".equals(emergency.getEmergencyLevel())) {
            priority = "high";
        } else {
            priority = "medium";
        }

        // 发送通知给所有相关人员
        int successCount = 0;
        int failedCount = 0;

        for (Integer userId : userIds) {
            try {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setNotificationType("emergency");
                notification.setTitle(title);
                notification.setContent(content.toString());
                notification.setRelatedId(emergencyId);
                notification.setRelatedType("emergency");
                notification.setPriority(priority);
                notification.setIsRead(false);
                notification.setCreatedAt(LocalDateTime.now());
                notification.setExpireTime(LocalDateTime.now().plusDays(getExpireDaysByPriority(priority)));

                int result = notificationMapper.insert(notification);
                if (result > 0) {
                    successCount++;
                } else {
                    failedCount++;
                    log.error("发送紧急通知失败: userId={}, emergencyId={}", userId, emergencyId);
                }
            } catch (Exception e) {
                failedCount++;
                log.error("发送紧急通知异常: userId={}, emergencyId={}", userId, emergencyId, e);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("emergencyId", emergencyId);
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        result.put("totalRecipients", userIds.size());
        result.put("emergencyLevel", emergency.getEmergencyLevel());
        result.put("priority", priority);

        return CommonDTO.success(String.format("紧急通知发送完成，成功：%d，失败：%d", successCount, failedCount), result);
    }

    @Override
    @Transactional
    public CommonDTO sendServiceRequestNotification(Integer requestId) {
        // 参数验证
        if (requestId == null || requestId <= 0) {
            return CommonDTO.error("服务请求ID不能为空且必须大于0");
        }

        // 获取服务请求信息
        Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
        if (!requestOpt.isPresent()) {
            return CommonDTO.error(404, "服务请求不存在");
        }

        ServiceRequest serviceRequest = requestOpt.get();

        // 确定通知接收人
        List<Integer> userIds = new ArrayList<>();

        // 提交人
        if (serviceRequest.getSubmitId() != null) {
            userIds.add(serviceRequest.getSubmitId());
        }

        // 老人
        if (serviceRequest.getElderId() != null) {
            userIds.add(serviceRequest.getElderId());
        }

        // 分配的员工
        if (serviceRequest.getAssignedStaffId() != null) {
            userIds.add(serviceRequest.getAssignedStaffId());
        }

        // 根据状态决定是否通知管理员
        if ("pending".equals(serviceRequest.getStatus()) || "escalated".equals(serviceRequest.getStatus())) {
            // 获取所有管理员用户
            List<User> admins = userMapper.findByUserType("admin");
            admins.stream()
                    .map(User::getUserId)
                    .forEach(userIds::add);
        }

        if (userIds.isEmpty()) {
            return CommonDTO.error("服务请求无相关人员");
        }

        // 根据状态生成通知内容
        String title = "";
        String content = "";
        String priority = "medium";

        switch (serviceRequest.getStatus().toLowerCase()) {
            case "pending":
                title = "新服务请求待处理";
                content = String.format("服务请求 %d：老人ID %d，请及时处理", requestId, serviceRequest.getElderId());
                priority = "high";
                break;
            case "assigned":
                title = "服务请求已分配";
                content = String.format("服务请求 %d 已分配给员工 %d", requestId, serviceRequest.getAssignedStaffId());
                priority = "medium";
                break;
            case "in_progress":
                title = "服务进行中";
                content = String.format("服务请求 %d 正在进行中", requestId);
                priority = "medium";
                break;
            case "completed":
                title = "服务完成";
                content = String.format("服务请求 %d 已完成", requestId);
                priority = "low";
                break;
            case "cancelled":
                title = "服务已取消";
                content = String.format("服务请求 %d 已取消", requestId);
                priority = "low";
                break;
            default:
                title = "服务请求通知";
                content = String.format("服务请求 %d 状态更新为：%s", requestId, serviceRequest.getStatus());
        }

        // 发送通知给所有相关人员
        int successCount = 0;
        int failedCount = 0;

        for (Integer userId : userIds) {
            try {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setNotificationType("service");
                notification.setTitle(title);
                notification.setContent(content);
                notification.setRelatedId(requestId);
                notification.setRelatedType("request");
                notification.setPriority(priority);
                notification.setIsRead(false);
                notification.setCreatedAt(LocalDateTime.now());
                notification.setExpireTime(LocalDateTime.now().plusDays(getExpireDaysByPriority(priority)));

                int result = notificationMapper.insert(notification);
                if (result > 0) {
                    successCount++;
                } else {
                    failedCount++;
                    log.error("发送服务请求通知失败: userId={}, requestId={}", userId, requestId);
                }
            } catch (Exception e) {
                failedCount++;
                log.error("发送服务请求通知异常: userId={}, requestId={}", userId, requestId, e);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("requestId", requestId);
        result.put("status", serviceRequest.getStatus());
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        result.put("totalRecipients", userIds.size());

        return CommonDTO.success(String.format("服务请求通知发送完成，成功：%d，失败：%d", successCount, failedCount), result);
    }

    @Override
    @Transactional
    public CommonDTO cleanupExpiredNotifications() {
        // 查找过期通知
        List<Notification> expiredNotifications = notificationMapper.findExpiredNotifications();

        if (expiredNotifications.isEmpty()) {
            return CommonDTO.success("没有过期通知需要清理", null);
        }

        // 删除过期通知
        int deletedCount = notificationMapper.deleteExpiredNotifications();

        Map<String, Object> result = new HashMap<>();
        result.put("totalExpired", expiredNotifications.size());
        result.put("deletedCount", deletedCount);
        result.put("cleanupTime", LocalDateTime.now());

        // 记录清理日志
        log.info("清理了{}条过期通知，总共发现{}条过期通知", deletedCount, expiredNotifications.size());

        return CommonDTO.success(String.format("清理完成，删除了%d条过期通知", deletedCount), result);
    }

    // 辅助方法

    /**
     * 将Notification转换为NotificationDTO
     */
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        BeanUtils.copyProperties(notification, dto);
        return dto;
    }

    /**
     * 获取紧急程度文本
     */
    private String getEmergencyLevelText(String level) {
        if (level == null) {
            return "未知";
        }

        switch (level.toLowerCase()) {
            case "low": return "低";
            case "medium": return "中";
            case "high": return "高";
            case "critical": return "危急";
            default: return level;
        }
    }

    /**
     * 根据通知类型获取默认优先级
     */
    private String getDefaultPriority(String notificationType) {
        if (notificationType == null) {
            return "medium";
        }

        switch (notificationType.toLowerCase()) {
            case "emergency":
                return "urgent";
            case "order":
                return "high";
            case "payment":
                return "medium";
            case "service":
                return "medium";
            case "review":
                return "low";
            case "system":
                return "low";
            default:
                return "medium";
        }
    }

    /**
     * 根据优先级获取过期天数
     */
    private int getExpireDaysByPriority(String priority) {
        if (priority == null) {
            return 7;
        }

        switch (priority.toLowerCase()) {
            case "urgent":
                return 30; // 紧急通知保留30天
            case "high":
                return 14; // 高优先级通知保留14天
            case "medium":
                return 7;  // 中优先级通知保留7天
            case "low":
                return 3;  // 低优先级通知保留3天
            default:
                return 7;
        }
    }

    /**
     * 获取优先级权重
     */
    private int getPriorityWeight(String priority) {
        if (priority == null) {
            return 2;
        }

        switch (priority.toLowerCase()) {
            case "urgent":
                return 4;
            case "high":
                return 3;
            case "medium":
                return 2;
            case "low":
                return 1;
            default:
                return 2;
        }
    }

    /**
     * 发送支付通知
     */
    @Transactional
    public CommonDTO sendPaymentNotification(Integer orderId, String paymentStatus) {
        if (orderId == null || orderId <= 0) {
            return CommonDTO.error("订单ID不能为空且必须大于0");
        }

        // 获取订单信息
        Optional<Order> orderOpt = orderMapper.findById(orderId);
        if (!orderOpt.isPresent()) {
            return CommonDTO.error(404, "订单不存在");
        }

        Order order = orderOpt.get();

        // 确定通知接收人
        List<Integer> userIds = new ArrayList<>();
        if (order.getElderId() != null) {
            userIds.add(order.getElderId());
        }
        if (order.getStaffId() != null) {
            userIds.add(order.getStaffId());
        }

        String title = "";
        String content = "";
        String priority = "medium";

        switch (paymentStatus.toLowerCase()) {
            case "paid":
                title = "支付成功通知";
                content = String.format("订单 %d 支付成功，金额：%s", orderId, order.getFinalAmount());
                break;
            case "unpaid":
                title = "待支付提醒";
                content = String.format("订单 %d 待支付，请及时完成支付", orderId);
                priority = "high";
                break;
            case "refunded":
                title = "退款通知";
                content = String.format("订单 %d 已退款，退款金额：%s", orderId, order.getFinalAmount());
                break;
            default:
                title = "支付状态更新";
                content = String.format("订单 %d 支付状态已更新为：%s", orderId, paymentStatus);
        }

        // 发送通知
        int successCount = 0;
        int failedCount = 0;

        for (Integer userId : userIds) {
            try {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setNotificationType("payment");
                notification.setTitle(title);
                notification.setContent(content);
                notification.setRelatedId(orderId);
                notification.setRelatedType("order");
                notification.setPriority(priority);
                notification.setIsRead(false);
                notification.setCreatedAt(LocalDateTime.now());
                notification.setExpireTime(LocalDateTime.now().plusDays(getExpireDaysByPriority(priority)));

                int result = notificationMapper.insert(notification);
                if (result > 0) {
                    successCount++;
                } else {
                    failedCount++;
                }
            } catch (Exception e) {
                failedCount++;
                log.error("发送支付通知异常: userId={}, orderId={}", userId, orderId, e);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("paymentStatus", paymentStatus);
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);

        return CommonDTO.success(String.format("支付通知发送完成，成功：%d，失败：%d", successCount, failedCount), result);
    }

    /**
     * 发送评价通知
     */
    @Transactional
    public CommonDTO sendReviewNotification(Integer orderId, Integer rating) {
        if (orderId == null || orderId <= 0) {
            return CommonDTO.error("订单ID不能为空且必须大于0");
        }

        // 获取订单信息
        Optional<Order> orderOpt = orderMapper.findById(orderId);
        if (!orderOpt.isPresent()) {
            return CommonDTO.error(404, "订单不存在");
        }

        Order order = orderOpt.get();

        // 通知员工
        if (order.getStaffId() == null) {
            return CommonDTO.error("订单无分配员工，无法发送评价通知");
        }

        String title = "收到新的评价";
        String content = String.format("订单 %d 收到了评价，评分：%d星", orderId, rating);
        String priority = "low";

        // 根据评分调整内容
        if (rating >= 4) {
            content = String.format("订单 %d 收到了好评，评分：%d星，感谢您的优质服务！", orderId, rating);
        } else if (rating <= 2) {
            content = String.format("订单 %d 收到了评价，评分：%d星，请关注服务改进", orderId, rating);
            priority = "medium";
        }

        try {
            Notification notification = new Notification();
            notification.setUserId(order.getStaffId());
            notification.setNotificationType("review");
            notification.setTitle(title);
            notification.setContent(content);
            notification.setRelatedId(orderId);
            notification.setRelatedType("order");
            notification.setPriority(priority);
            notification.setIsRead(false);
            notification.setCreatedAt(LocalDateTime.now());
            notification.setExpireTime(LocalDateTime.now().plusDays(getExpireDaysByPriority(priority)));

            int result = notificationMapper.insert(notification);
            if (result > 0) {
                return CommonDTO.success("评价通知发送成功", null);
            } else {
                return CommonDTO.error("评价通知发送失败");
            }
        } catch (Exception e) {
            log.error("发送评价通知异常: orderId={}, staffId={}", orderId, order.getStaffId(), e);
            return CommonDTO.error("发送评价通知异常");
        }
    }

    /**
     * 获取通知详情
     */
    public CommonDTO getNotificationDetail(Integer notificationId) {
        if (notificationId == null || notificationId <= 0) {
            return CommonDTO.error("通知ID不能为空且必须大于0");
        }

        Optional<Notification> notificationOpt = notificationMapper.findById(notificationId);
        if (!notificationOpt.isPresent()) {
            return CommonDTO.error(404, "通知不存在");
        }

        Notification notification = notificationOpt.get();

        // 如果需要，获取相关实体信息
        Map<String, Object> detail = new HashMap<>();
        detail.put("notification", convertToDTO(notification));

        // 根据相关类型获取详细信息
        if (notification.getRelatedId() != null && notification.getRelatedType() != null) {
            switch (notification.getRelatedType().toLowerCase()) {
                case "order":
                    Optional<Order> orderOpt = orderMapper.findById(notification.getRelatedId());
                    orderOpt.ifPresent(order -> detail.put("relatedOrder", order));
                    break;
                case "emergency":
                    Optional<EmergencyCallLog> emergencyOpt = emergencyCallLogMapper.findById(notification.getRelatedId());
                    emergencyOpt.ifPresent(emergency -> detail.put("relatedEmergency", emergency));
                    break;
                case "request":
                    Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(notification.getRelatedId());
                    requestOpt.ifPresent(request -> detail.put("relatedRequest", request));
                    break;
            }
        }

        return CommonDTO.success("获取通知详情成功", detail);
    }
}