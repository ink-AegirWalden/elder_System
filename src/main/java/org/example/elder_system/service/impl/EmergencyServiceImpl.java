package org.example.elder_system.service.impl;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.*;
import org.example.elder_system.mapper.*;
import org.example.elder_system.service.EmergencyService;
import org.example.elder_system.service.dto.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmergencyServiceImpl implements EmergencyService {

    private final EmergencyCallLogMapper emergencyCallLogMapper;
    private final EmergencyCallStaffMapper emergencyCallStaffMapper;
    private final NormalUserMapper normalUserMapper;
    private final StaffMapper staffMapper;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public CommonDTO recordEmergencyCall(EmergencyCallDTO callDTO) {
        // 参数验证
        if (callDTO.getElderId() == null || callDTO.getElderId() <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (!StringUtils.hasText(callDTO.getCalledPhone())) {
            return CommonDTO.error("呼出电话不能为空");
        }

        // 验证老人用户是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(callDTO.getElderId());
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        // 创建紧急呼叫记录
        EmergencyCallLog callLog = new EmergencyCallLog();
        BeanUtils.copyProperties(callDTO, callLog);

        // 设置默认值
        if (callDTO.getCallTime() == null) {
            callLog.setCallTime(LocalDateTime.now());
        }

        if (!StringUtils.hasText(callLog.getPhoneStatus())) {
            callLog.setPhoneStatus("calling"); // 呼叫中
        }

        if (!StringUtils.hasText(callLog.getEmergencyLevel())) {
            // 根据近期的呼叫频率确定紧急程度
            int recentCalls = emergencyCallLogMapper.countRecentCallsByElderId(callDTO.getElderId());
            if (recentCalls >= 3) {
                callLog.setEmergencyLevel("high"); // 高频呼叫，高紧急度
            } else {
                callLog.setEmergencyLevel("medium"); // 默认中等紧急度
            }
        }

        // 保存紧急呼叫记录
        int result = emergencyCallLogMapper.insert(callLog);
        if (result <= 0) {
            log.error("保存紧急呼叫记录失败: {}", callDTO);
            return CommonDTO.error("保存紧急呼叫记录失败");
        }

        // 设置返回的logId
        callDTO.setLogId(callLog.getLogId());

        // 发送通知给相关人员
        sendEmergencyNotification(callLog);

        return CommonDTO.success("紧急呼叫记录创建成功", convertToCallDTO(callLog));
    }

    @Override
    @Transactional
    public CommonDTO assignEmergencyStaff(Integer logId, Integer staffId) {
        // 参数验证
        if (logId == null || logId <= 0) {
            return CommonDTO.error("呼叫记录ID不能为空且必须大于0");
        }

        if (staffId == null || staffId <= 0) {
            return CommonDTO.error("员工ID不能为空且必须大于0");
        }

        // 验证紧急呼叫记录是否存在
        Optional<EmergencyCallLog> callOpt = emergencyCallLogMapper.findById(logId);
        if (!callOpt.isPresent()) {
            return CommonDTO.error(404, "紧急呼叫记录不存在");
        }

        EmergencyCallLog callLog = callOpt.get();

        // 验证员工是否存在且状态正常
        Optional<Staff> staffOpt = staffMapper.findById(staffId);
        if (!staffOpt.isPresent()) {
            return CommonDTO.error(404, "员工不存在");
        }

        Staff staff = staffOpt.get();
        if (!"active".equals(staff.getStatus())) {
            return CommonDTO.error("员工状态异常，无法指派");
        }

        // 检查是否已指派过该员工
        List<EmergencyCallStaff> existingResponses = emergencyCallStaffMapper.findByLogId(logId);
        boolean alreadyAssigned = existingResponses.stream()
                .anyMatch(response -> response.getStaffId().equals(staffId));

        if (alreadyAssigned) {
            return CommonDTO.error("该员工已被指派到此次紧急呼叫");
        }

        // 创建紧急响应记录
        EmergencyCallStaff response = new EmergencyCallStaff();
        response.setLogId(logId);
        response.setStaffId(staffId);
        response.setElderId(callLog.getElderId());
        response.setStaffStatus("dispatched"); // 已派遣
        response.setElderStatus("waiting"); // 等待处理
        response.setFinishStatus(false);
        response.setDispatchTime(LocalDateTime.now());
        response.setCallAddress(callLog.getCallAddress());

        // 保存响应记录
        int result = emergencyCallStaffMapper.insert(response);
        if (result <= 0) {
            log.error("指派员工失败, logId: {}, staffId: {}", logId, staffId);
            return CommonDTO.error("指派员工失败");
        }

        // 更新紧急呼叫记录的处理人
        callLog.setHandledBy(staffId);
        emergencyCallLogMapper.update(callLog);

        // 发送通知给员工
        sendDispatchNotification(response, staff);

        return CommonDTO.success("员工指派成功", convertToResponseDTO(response));
    }

    @Override
    public CommonDTO updateEmergencyResponse(Integer responseId, EmergencyResponseDTO updateDTO) {
        // 参数验证
        if (responseId == null || responseId <= 0) {
            return CommonDTO.error("响应ID不能为空且必须大于0");
        }

        // 验证响应记录是否存在
        Optional<EmergencyCallStaff> responseOpt = emergencyCallStaffMapper.findById(responseId);
        if (!responseOpt.isPresent()) {
            return CommonDTO.error(404, "紧急响应记录不存在");
        }

        EmergencyCallStaff response = responseOpt.get();

        // 更新字段
        if (StringUtils.hasText(updateDTO.getStaffStatus())) {
            response.setStaffStatus(updateDTO.getStaffStatus());
        }

        if (StringUtils.hasText(updateDTO.getElderStatus())) {
            response.setElderStatus(updateDTO.getElderStatus());
        }

        if (updateDTO.getArrivalTime() != null) {
            response.setArrivalTime(updateDTO.getArrivalTime());
        }

        if (updateDTO.getCompletionTime() != null) {
            response.setCompletionTime(updateDTO.getCompletionTime());
        }

        if (updateDTO.getFinishStatus() != null) {
            response.setFinishStatus(updateDTO.getFinishStatus());
        }

        if (StringUtils.hasText(updateDTO.getRemarks())) {
            response.setRemarks(updateDTO.getRemarks());
        }

        response.setUpdatedAt(LocalDateTime.now());

        // 更新响应记录
        int result = emergencyCallStaffMapper.update(response);
        if (result > 0) {
            return CommonDTO.success("紧急响应更新成功", convertToResponseDTO(response));
        } else {
            return CommonDTO.error("紧急响应更新失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO completeEmergencyResponse(Integer responseId, String remarks) {
        // 参数验证
        if (responseId == null || responseId <= 0) {
            return CommonDTO.error("响应ID不能为空且必须大于0");
        }

        // 验证响应记录是否存在
        Optional<EmergencyCallStaff> responseOpt = emergencyCallStaffMapper.findById(responseId);
        if (!responseOpt.isPresent()) {
            return CommonDTO.error(404, "紧急响应记录不存在");
        }

        EmergencyCallStaff response = responseOpt.get();

        // 检查是否已处理完成
        if (Boolean.TRUE.equals(response.getFinishStatus())) {
            return CommonDTO.error("该响应已处理完成，无需重复操作");
        }

        // 更新响应记录
        response.setStaffStatus("completed");
        response.setFinishStatus(true);
        response.setCompletionTime(LocalDateTime.now());

        if (StringUtils.hasText(remarks)) {
            response.setRemarks(remarks);
        }

        int result = emergencyCallStaffMapper.completeResponse(responseId);
        if (result <= 0) {
            result = emergencyCallStaffMapper.update(response);
        }

        if (result > 0) {
            // 更新员工评分（根据响应时间）
            updateStaffRating(response);

            // 发送完成通知
            sendCompletionNotification(response);

            return CommonDTO.success("紧急响应完成成功", convertToResponseDTO(response));
        } else {
            return CommonDTO.error("紧急响应完成失败");
        }
    }

    @Override
    public CommonDTO getEmergencyCall(Integer logId) {
        if (logId == null || logId <= 0) {
            return CommonDTO.error("呼叫记录ID不能为空且必须大于0");
        }

        Optional<EmergencyCallLog> callOpt = emergencyCallLogMapper.findById(logId);
        if (callOpt.isPresent()) {
            EmergencyCallLog callLog = callOpt.get();

            // 获取关联的响应记录
            List<EmergencyCallStaff> responses = emergencyCallStaffMapper.findByLogId(logId);
            List<EmergencyResponseDTO> responseDTOs = responses.stream()
                    .map(this::convertToResponseDTO)
                    .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("callInfo", convertToCallDTO(callLog));
            result.put("responses", responseDTOs);
            result.put("responseCount", responseDTOs.size());

            return CommonDTO.success("获取紧急呼叫信息成功", result);
        } else {
            return CommonDTO.error(404, "紧急呼叫记录不存在");
        }
    }

    @Override
    public PageDTO<EmergencyCallDTO> getEmergencyCalls(Integer elderId, Integer pageNum, Integer pageSize) {
        // 设置默认值
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 获取所有紧急呼叫记录（根据elderId筛选）
        List<EmergencyCallLog> allCalls;
        if (elderId != null && elderId > 0) {
            allCalls = emergencyCallLogMapper.findByElderId(elderId);
        } else {
            allCalls = emergencyCallLogMapper.findAll();
        }

        // 按时间倒序排序
        allCalls.sort(Comparator.comparing(EmergencyCallLog::getCallTime).reversed());

        // 计算分页
        int total = allCalls.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        int startIndex = Math.min(offset, total);
        int endIndex = Math.min(startIndex + pageSize, total);

        // 获取分页数据
        List<EmergencyCallDTO> pageList;
        if (startIndex < total) {
            pageList = allCalls.subList(startIndex, endIndex).stream()
                    .map(this::convertToCallDTO)
                    .collect(Collectors.toList());
        } else {
            pageList = new ArrayList<>();
        }

        return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
    }

    @Override
    public List<EmergencyCallDTO> getRecentEmergencyCalls(Integer hours) {
        if (hours == null || hours <= 0) {
            hours = 24; // 默认最近24小时
        }

        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        LocalDateTime endTime = LocalDateTime.now();

        List<EmergencyCallLog> recentCalls = emergencyCallLogMapper.findByTimeRange(startTime, endTime);

        return recentCalls.stream()
                .sorted(Comparator.comparing(EmergencyCallLog::getCallTime).reversed())
                .map(this::convertToCallDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CommonDTO getEmergencyStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        // 设置默认时间范围（最近30天）
        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(30);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        // 获取时间范围内的紧急呼叫
        List<EmergencyCallLog> calls = emergencyCallLogMapper.findByTimeRange(startTime, endTime);

        // 获取时间范围内的响应记录
        List<EmergencyCallStaff> responses = new ArrayList<>();
        for (EmergencyCallLog call : calls) {
            responses.addAll(emergencyCallStaffMapper.findByLogId(call.getLogId()));
        }

        // 计算统计信息
        Map<String, Object> stats = new HashMap<>();

        // 基础统计
        stats.put("totalCalls", calls.size());
        stats.put("totalResponses", responses.size());

        // 按紧急程度统计
        Map<String, Long> levelStats = calls.stream()
                .collect(Collectors.groupingBy(
                        EmergencyCallLog::getEmergencyLevel,
                        Collectors.counting()
                ));
        stats.put("callsByLevel", levelStats);

        // 按处理状态统计
        long handledCalls = calls.stream()
                .filter(call -> call.getHandledBy() != null)
                .count();
        stats.put("handledCalls", handledCalls);
        stats.put("unhandledCalls", calls.size() - handledCalls);

        // 响应统计
        long completedResponses = responses.stream()
                .filter(response -> Boolean.TRUE.equals(response.getFinishStatus()))
                .count();
        stats.put("completedResponses", completedResponses);
        stats.put("inProgressResponses", responses.size() - completedResponses);

        // 平均响应时间（从呼叫到派遣）
        List<Long> dispatchTimes = responses.stream()
                .filter(r -> r.getDispatchTime() != null)
                .map(r -> {
                    Optional<EmergencyCallLog> call = calls.stream()
                            .filter(c -> c.getLogId().equals(r.getLogId()))
                            .findFirst();
                    if (call.isPresent()) {
                        return ChronoUnit.MINUTES.between(
                                call.get().getCallTime(),
                                r.getDispatchTime()
                        );
                    }
                    return 0L;
                })
                .filter(t -> t > 0)
                .collect(Collectors.toList());

        double avgDispatchTime = dispatchTimes.isEmpty() ? 0 :
                dispatchTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        stats.put("avgDispatchMinutes", Math.round(avgDispatchTime * 100.0) / 100.0);

        // 按时间段统计（小时）
        Map<Integer, Long> hourlyStats = calls.stream()
                .collect(Collectors.groupingBy(
                        call -> call.getCallTime().getHour(),
                        Collectors.counting()
                ));
        stats.put("callsByHour", hourlyStats);

        stats.put("startTime", startTime);
        stats.put("endTime", endTime);

        return CommonDTO.success("获取紧急呼叫统计成功", stats);
    }

    @Override
    public List<EmergencyResponseDTO> getStaffResponses(Integer staffId) {
        if (staffId == null || staffId <= 0) {
            return new ArrayList<>();
        }

        List<EmergencyCallStaff> responses = emergencyCallStaffMapper.findByStaffId(staffId);

        return responses.stream()
                .sorted(Comparator.comparing(EmergencyCallStaff::getDispatchTime).reversed())
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmergencyCallDTO> getUnhandledEmergencyCalls() {
        // 获取所有紧急呼叫记录
        List<EmergencyCallLog> allCalls = emergencyCallLogMapper.findAll();

        // 过滤未处理的记录（handledBy为null或响应未完成）
        return allCalls.stream()
                .filter(call -> {
                    // 如果没有指派处理人
                    if (call.getHandledBy() == null) {
                        return true;
                    }

                    // 如果有指派处理人，检查是否有未完成的响应
                    List<EmergencyCallStaff> responses = emergencyCallStaffMapper.findByLogId(call.getLogId());
                    return responses.stream()
                            .noneMatch(response -> Boolean.TRUE.equals(response.getFinishStatus()));
                })
                .sorted(Comparator.comparing(EmergencyCallLog::getCallTime).reversed())
                .map(this::convertToCallDTO)
                .collect(Collectors.toList());
    }

    // 辅助方法

    /**
     * 将EmergencyCallLog转换为EmergencyCallDTO
     */
    private EmergencyCallDTO convertToCallDTO(EmergencyCallLog callLog) {
        EmergencyCallDTO dto = new EmergencyCallDTO();
        BeanUtils.copyProperties(callLog, dto);
        return dto;
    }

    /**
     * 将EmergencyCallStaff转换为EmergencyResponseDTO
     */
    private EmergencyResponseDTO convertToResponseDTO(EmergencyCallStaff response) {
        EmergencyResponseDTO dto = new EmergencyResponseDTO();
        BeanUtils.copyProperties(response, dto);
        return dto;
    }

    /**
     * 发送紧急通知
     */
    private void sendEmergencyNotification(EmergencyCallLog callLog) {
        try {
            Notification notification = new Notification();
            notification.setUserId(callLog.getElderId());
            notification.setNotificationType("emergency_call");
            notification.setTitle("紧急呼叫通知");
            notification.setContent(String.format(
                    "老人 %d 发起了紧急呼叫，紧急程度：%s，位置：%s",
                    callLog.getElderId(),
                    getEmergencyLevelText(callLog.getEmergencyLevel()),
                    callLog.getCallAddress()
            ));
            notification.setIsRead(false);
            notification.setCreatedAt(LocalDateTime.now());

            // 保存通知
            notificationMapper.insert(notification);

            log.info("紧急通知已发送，logId: {}, elderId: {}",
                    callLog.getLogId(), callLog.getElderId());

        } catch (Exception e) {
            log.error("发送紧急通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发送派遣通知给员工
     */
    private void sendDispatchNotification(EmergencyCallStaff response, Staff staff) {
        try {
            Notification notification = new Notification();
            notification.setUserId(staff.getUserId());
            notification.setNotificationType("emergency_dispatch");
            notification.setTitle("紧急任务派遣");
            notification.setContent(String.format(
                    "您已被指派处理紧急呼叫（ID: %d），请尽快处理。老人位置：%s",
                    response.getLogId(),
                    response.getCallAddress()
            ));
            notification.setIsRead(false);
            notification.setCreatedAt(LocalDateTime.now());

            // 保存通知
            notificationMapper.insert(notification);

            log.info("派遣通知已发送给员工 {}，responseId: {}",
                    staff.getStaffId(), response.getResponseId());

        } catch (Exception e) {
            log.error("发送派遣通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发送完成通知
     */
    private void sendCompletionNotification(EmergencyCallStaff response) {
        try {
            // 通知老人
            Notification elderNotification = new Notification();
            elderNotification.setUserId(response.getElderId());
            elderNotification.setNotificationType("emergency_completion");
            elderNotification.setTitle("紧急处理完成");
            elderNotification.setContent("您的紧急呼叫已处理完成，感谢您的配合。");
            elderNotification.setIsRead(false);
            elderNotification.setCreatedAt(LocalDateTime.now());
            notificationMapper.insert(elderNotification);

            // 通知管理员（假设admin用户ID为1）
            Notification adminNotification = new Notification();
            adminNotification.setUserId(1);
            adminNotification.setNotificationType("emergency_report");
            adminNotification.setTitle("紧急任务完成报告");
            adminNotification.setContent(String.format(
                    "紧急呼叫 %d 已处理完成，处理人：%d",
                    response.getLogId(), response.getStaffId()
            ));
            adminNotification.setIsRead(false);
            adminNotification.setCreatedAt(LocalDateTime.now());
            notificationMapper.insert(adminNotification);

            log.info("完成通知已发送，responseId: {}", response.getResponseId());

        } catch (Exception e) {
            log.error("发送完成通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 更新员工评分
     */
    private void updateStaffRating(EmergencyCallStaff response) {
        try {
            Optional<Staff> staffOpt = staffMapper.findById(response.getStaffId());
            if (staffOpt.isPresent()) {
                Staff staff = staffOpt.get();

                // 计算响应时间得分（0-5分）
                double timeScore = calculateResponseTimeScore(response);

                // 更新评分
                BigDecimal currentRating = staff.getRating() != null ? staff.getRating() : BigDecimal.ZERO;
                Integer currentCount = staff.getRatingCount() != null ? staff.getRatingCount() : 0;

                BigDecimal newRating = currentRating
                        .multiply(BigDecimal.valueOf(currentCount))
                        .add(BigDecimal.valueOf(timeScore))
                        .divide(BigDecimal.valueOf(currentCount + 1), 2, BigDecimal.ROUND_HALF_UP);

                staffMapper.updateRating(response.getStaffId(), newRating, currentCount + 1);

                log.info("员工评分已更新，staffId: {}, 新评分: {}",
                        response.getStaffId(), newRating);
            }
        } catch (Exception e) {
            log.error("更新员工评分失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 计算响应时间得分
     */
    private double calculateResponseTimeScore(EmergencyCallStaff response) {
        if (response.getArrivalTime() == null || response.getDispatchTime() == null) {
            return 3.0; // 默认分
        }

        long minutes = ChronoUnit.MINUTES.between(
                response.getDispatchTime(),
                response.getArrivalTime()
        );

        // 评分规则：
        // 0-15分钟：5分
        // 15-30分钟：4分
        // 30-60分钟：3分
        // 60-90分钟：2分
        // 90分钟以上：1分
        if (minutes <= 15) return 5.0;
        if (minutes <= 30) return 4.0;
        if (minutes <= 60) return 3.0;
        if (minutes <= 90) return 2.0;
        return 1.0;
    }

    /**
     * 获取紧急程度文本
     */
    private String getEmergencyLevelText(String level) {
        switch (level) {
            case "low": return "低";
            case "medium": return "中";
            case "high": return "高";
            case "critical": return "危急";
            default: return "未知";
        }
    }
}