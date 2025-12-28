package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.StaffSchedule;
import org.example.elder_system.mapper.StaffScheduleMapper;
import org.example.elder_system.service.StaffScheduleService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffScheduleServiceImpl implements StaffScheduleService {

    private final StaffScheduleMapper staffScheduleMapper;

    /**
     * 获取日程详情
     */
    @Override
    public CommonDTO getSchedule(Integer scheduleId) {
        try {
            if (scheduleId == null) {
                return CommonDTO.error("日程ID不能为空");
            }

            Optional<StaffSchedule> scheduleOpt = staffScheduleMapper.findById(scheduleId);
            if (scheduleOpt.isEmpty()) {
                return CommonDTO.error(404, "日程不存在");
            }

            return CommonDTO.success(scheduleOpt.get());
        } catch (Exception e) {
            log.error("获取日程详情失败，scheduleId: {}", scheduleId, e);
            return CommonDTO.error("获取日程详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取员工的日程列表（分页）
     */
    @Override
    public PageDTO<StaffSchedule> getSchedulesByStaffId(Integer staffId, Integer pageNum, Integer pageSize) {
        try {
            // 参数验证
            if (staffId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            List<StaffSchedule> schedules = staffScheduleMapper.findByStaffId(staffId);

            // 按开始时间排序
            schedules.sort(Comparator.comparing(StaffSchedule::getBusyTimeStart));

            // 分页处理
            int total = schedules.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<StaffSchedule> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = schedules.subList(startIndex, endIndex);
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取员工日程列表失败，staffId: {}", staffId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 获取服务的日程列表（分页）
     */
    @Override
    public PageDTO<StaffSchedule> getSchedulesByServiceId(Integer serviceId, Integer pageNum, Integer pageSize) {
        try {
            // 参数验证
            if (serviceId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            List<StaffSchedule> schedules = staffScheduleMapper.findByServiceId(serviceId);

            // 按开始时间排序
            schedules.sort(Comparator.comparing(StaffSchedule::getBusyTimeStart));

            // 分页处理
            int total = schedules.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<StaffSchedule> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = schedules.subList(startIndex, endIndex);
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取服务日程列表失败，serviceId: {}", serviceId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 根据状态获取日程列表
     */
    @Override
    public List<StaffSchedule> getSchedulesByStatus(String status) {
        try {
            if (!StringUtils.hasText(status)) {
                return Collections.emptyList();
            }

            List<StaffSchedule> schedules = staffScheduleMapper.findByStatus(status);

            // 按开始时间排序
            schedules.sort(Comparator.comparing(StaffSchedule::getBusyTimeStart));

            return schedules;
        } catch (Exception e) {
            log.error("根据状态获取日程列表失败，status: {}", status, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取时间范围内的所有日程
     */
    @Override
    public List<StaffSchedule> getSchedulesByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            // 参数验证
            if (startTime == null || endTime == null) {
                return Collections.emptyList();
            }

            if (startTime.isAfter(endTime)) {
                return Collections.emptyList();
            }

            List<StaffSchedule> schedules = staffScheduleMapper.findByTimeRange(startTime, endTime);

            // 按开始时间排序
            schedules.sort(Comparator.comparing(StaffSchedule::getBusyTimeStart));

            return schedules;
        } catch (Exception e) {
            log.error("获取时间范围内日程失败，startTime: {}, endTime: {}", startTime, endTime, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取员工在时间范围内的日程
     */
    @Override
    public List<StaffSchedule> getSchedulesByStaffAndTimeRange(Integer staffId, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            // 参数验证
            if (staffId == null || startTime == null || endTime == null) {
                return Collections.emptyList();
            }

            if (startTime.isAfter(endTime)) {
                return Collections.emptyList();
            }

            List<StaffSchedule> schedules = staffScheduleMapper.findByStaffAndTimeRange(staffId, startTime, endTime);

            // 按开始时间排序
            schedules.sort(Comparator.comparing(StaffSchedule::getBusyTimeStart));

            return schedules;
        } catch (Exception e) {
            log.error("获取员工时间范围内日程失败，staffId: {}, startTime: {}, endTime: {}",
                    staffId, startTime, endTime, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取重复性日程
     */
    @Override
    public List<StaffSchedule> getRecurringSchedules() {
        try {
            List<StaffSchedule> schedules = staffScheduleMapper.findRecurringSchedules();

            // 按员工ID和开始时间排序
            schedules.sort(Comparator.comparing(StaffSchedule::getStaffId)
                    .thenComparing(StaffSchedule::getBusyTimeStart));

            return schedules;
        } catch (Exception e) {
            log.error("获取重复性日程失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 创建日程
     */
    @Override
    @Transactional
    public CommonDTO createSchedule(StaffSchedule schedule) {
        try {
            // 参数验证
            if (schedule == null) {
                return CommonDTO.error("日程信息不能为空");
            }

            if (schedule.getStaffId() == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            if (schedule.getBusyTimeStart() == null) {
                return CommonDTO.error("开始时间不能为空");
            }

            if (schedule.getBusyTimeEnd() == null) {
                return CommonDTO.error("结束时间不能为空");
            }

            // 验证时间有效性
            if (schedule.getBusyTimeStart().isAfter(schedule.getBusyTimeEnd())) {
                return CommonDTO.error("开始时间不能晚于结束时间");
            }

            // 验证状态
            if (!StringUtils.hasText(schedule.getStatus())) {
                schedule.setStatus("busy");
            } else if (!isValidStatus(schedule.getStatus())) {
                return CommonDTO.error("状态无效，应为：busy, leave, training, meeting");
            }

            // 验证日程类型
            if (!StringUtils.hasText(schedule.getScheduleType())) {
                schedule.setScheduleType("work");
            } else if (!isValidScheduleType(schedule.getScheduleType())) {
                return CommonDTO.error("日程类型无效，应为：work, service, unavailable");
            }

            // 验证重复模式
            if (Boolean.TRUE.equals(schedule.getIsRecurring())) {
                if (!StringUtils.hasText(schedule.getRecurringPattern())) {
                    return CommonDTO.error("重复性日程必须指定重复模式");
                }
                if (!isValidRecurringPattern(schedule.getRecurringPattern())) {
                    return CommonDTO.error("重复模式无效，应为：daily, weekly, monthly");
                }
            }

            // 检查时间冲突
            if (hasScheduleConflict(schedule)) {
                return CommonDTO.error("该时间段已有其他日程安排");
            }

            // 设置默认值
            if (schedule.getIsRecurring() == null) {
                schedule.setIsRecurring(false);
            }

            LocalDateTime now = LocalDateTime.now();
            schedule.setCreatedAt(now);
            schedule.setUpdatedAt(now);

            // 插入数据
            int result = staffScheduleMapper.insert(schedule);
            if (result <= 0) {
                return CommonDTO.error("创建日程失败");
            }

            log.info("创建日程成功，scheduleId: {}, staffId: {}, startTime: {}, endTime: {}",
                    schedule.getScheduleId(), schedule.getStaffId(),
                    schedule.getBusyTimeStart(), schedule.getBusyTimeEnd());

            return CommonDTO.success("日程创建成功", schedule);
        } catch (Exception e) {
            log.error("创建日程失败", e);
            throw new RuntimeException("创建日程失败：" + e.getMessage());
        }
    }

    /**
     * 更新日程
     */
    @Override
    @Transactional
    public CommonDTO updateSchedule(Integer scheduleId, StaffSchedule schedule) {
        try {
            // 参数验证
            if (scheduleId == null) {
                return CommonDTO.error("日程ID不能为空");
            }

            if (schedule == null) {
                return CommonDTO.error("日程信息不能为空");
            }

            // 检查日程是否存在
            Optional<StaffSchedule> existingOpt = staffScheduleMapper.findById(scheduleId);
            if (existingOpt.isEmpty()) {
                return CommonDTO.error(404, "日程不存在");
            }

            StaffSchedule existing = existingOpt.get();

            // 验证状态
            if (StringUtils.hasText(schedule.getStatus())) {
                if (!isValidStatus(schedule.getStatus())) {
                    return CommonDTO.error("状态无效，应为：busy, leave, training, meeting");
                }
                existing.setStatus(schedule.getStatus());
            }

            // 验证日程类型
            if (StringUtils.hasText(schedule.getScheduleType())) {
                if (!isValidScheduleType(schedule.getScheduleType())) {
                    return CommonDTO.error("日程类型无效，应为：work, service, unavailable");
                }
                existing.setScheduleType(schedule.getScheduleType());
            }

            // 验证时间
            boolean timeChanged = false;
            if (schedule.getBusyTimeStart() != null) {
                existing.setBusyTimeStart(schedule.getBusyTimeStart());
                timeChanged = true;
            }

            if (schedule.getBusyTimeEnd() != null) {
                existing.setBusyTimeEnd(schedule.getBusyTimeEnd());
                timeChanged = true;
            }

            // 检查时间有效性
            if (existing.getBusyTimeStart() != null && existing.getBusyTimeEnd() != null) {
                if (existing.getBusyTimeStart().isAfter(existing.getBusyTimeEnd())) {
                    return CommonDTO.error("开始时间不能晚于结束时间");
                }
            }

            // 如果时间有变化，检查时间冲突（排除自身）
            if (timeChanged && hasScheduleConflict(existing, scheduleId)) {
                return CommonDTO.error("该时间段已有其他日程安排");
            }

            // 更新其他字段
            if (schedule.getServiceId() != null) {
                existing.setServiceId(schedule.getServiceId());
            }

            if (StringUtils.hasText(schedule.getDescription())) {
                existing.setDescription(schedule.getDescription());
            }

            if (schedule.getIsRecurring() != null) {
                existing.setIsRecurring(schedule.getIsRecurring());
            }

            if (StringUtils.hasText(schedule.getRecurringPattern())) {
                if (!isValidRecurringPattern(schedule.getRecurringPattern())) {
                    return CommonDTO.error("重复模式无效，应为：daily, weekly, monthly");
                }
                existing.setRecurringPattern(schedule.getRecurringPattern());
            }

            // 更新更新时间
            existing.setUpdatedAt(LocalDateTime.now());

            // 执行更新
            int result = staffScheduleMapper.update(existing);
            if (result <= 0) {
                return CommonDTO.error("更新日程失败");
            }

            log.info("更新日程成功，scheduleId: {}, staffId: {}", scheduleId, existing.getStaffId());

            return CommonDTO.success("日程更新成功", existing);
        } catch (Exception e) {
            log.error("更新日程失败，scheduleId: {}", scheduleId, e);
            throw new RuntimeException("更新日程失败：" + e.getMessage());
        }
    }

    /**
     * 删除日程
     */
    @Override
    @Transactional
    public CommonDTO deleteSchedule(Integer scheduleId) {
        try {
            if (scheduleId == null) {
                return CommonDTO.error("日程ID不能为空");
            }

            // 检查日程是否存在
            Optional<StaffSchedule> scheduleOpt = staffScheduleMapper.findById(scheduleId);
            if (scheduleOpt.isEmpty()) {
                return CommonDTO.error(404, "日程不存在");
            }

            // 执行删除
            int result = staffScheduleMapper.delete(scheduleId);
            if (result <= 0) {
                return CommonDTO.error("删除日程失败");
            }

            log.info("删除日程成功，scheduleId: {}", scheduleId);

            return CommonDTO.success("日程删除成功", null);
        } catch (Exception e) {
            log.error("删除日程失败，scheduleId: {}", scheduleId, e);
            throw new RuntimeException("删除日程失败：" + e.getMessage());
        }
    }

    /**
     * 删除员工的所有日程
     */
    @Override
    @Transactional
    public CommonDTO deleteSchedulesByStaffId(Integer staffId) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 获取员工的所有日程
            List<StaffSchedule> schedules = staffScheduleMapper.findByStaffId(staffId);
            if (schedules.isEmpty()) {
                return CommonDTO.success("该员工没有日程安排", null);
            }

            // 执行删除
            int deletedCount = staffScheduleMapper.deleteByStaffId(staffId);

            log.info("删除员工所有日程成功，staffId: {}, 删除数量: {}", staffId, deletedCount);

            return CommonDTO.success("已删除 " + deletedCount + " 条日程记录", null);
        } catch (Exception e) {
            log.error("删除员工所有日程失败，staffId: {}", staffId, e);
            throw new RuntimeException("删除员工所有日程失败：" + e.getMessage());
        }
    }

    /**
     * 检查日程时间冲突
     */
    private boolean hasScheduleConflict(StaffSchedule schedule) {
        return hasScheduleConflict(schedule, null);
    }

    /**
     * 检查日程时间冲突（排除指定的日程ID）
     */
    private boolean hasScheduleConflict(StaffSchedule schedule, Integer excludeScheduleId) {
        try {
            if (schedule.getStaffId() == null || schedule.getBusyTimeStart() == null ||
                    schedule.getBusyTimeEnd() == null) {
                return false;
            }

            List<StaffSchedule> existingSchedules = staffScheduleMapper.findByStaffAndTimeRange(
                    schedule.getStaffId(), schedule.getBusyTimeStart(), schedule.getBusyTimeEnd());

            // 过滤掉排除的日程
            if (excludeScheduleId != null) {
                existingSchedules = existingSchedules.stream()
                        .filter(s -> !s.getScheduleId().equals(excludeScheduleId))
                        .collect(Collectors.toList());
            }

            // 检查时间重叠
            for (StaffSchedule existing : existingSchedules) {
                if (isTimeOverlap(schedule, existing)) {
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            log.error("检查日程冲突失败", e);
            return false;
        }
    }

    /**
     * 检查两个日程时间是否重叠
     */
    private boolean isTimeOverlap(StaffSchedule schedule1, StaffSchedule schedule2) {
        LocalDateTime start1 = schedule1.getBusyTimeStart();
        LocalDateTime end1 = schedule1.getBusyTimeEnd();
        LocalDateTime start2 = schedule2.getBusyTimeStart();
        LocalDateTime end2 = schedule2.getBusyTimeEnd();

        // 时间重叠的条件：start1 < end2 && start2 < end1
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    /**
     * 验证状态是否有效
     */
    private boolean isValidStatus(String status) {
        return status.equals("busy") ||
                status.equals("leave") ||
                status.equals("training") ||
                status.equals("meeting");
    }

    /**
     * 验证日程类型是否有效
     */
    private boolean isValidScheduleType(String scheduleType) {
        return scheduleType.equals("work") ||
                scheduleType.equals("service") ||
                scheduleType.equals("unavailable");
    }

    /**
     * 验证重复模式是否有效
     */
    private boolean isValidRecurringPattern(String recurringPattern) {
        return recurringPattern.equals("daily") ||
                recurringPattern.equals("weekly") ||
                recurringPattern.equals("monthly");
    }
}