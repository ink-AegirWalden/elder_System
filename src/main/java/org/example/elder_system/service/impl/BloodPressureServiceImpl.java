package org.example.elder_system.service.impl;

import lombok.Data;
import org.example.elder_system.entity.BloodPressure;
import org.example.elder_system.mapper.BloodPressureMapper;
import org.example.elder_system.service.BloodPressureService;
import org.example.elder_system.service.dto.BloodPressureDTO;
import org.example.elder_system.service.dto.CommonDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BloodPressureServiceImpl implements BloodPressureService {

    @Autowired
    private BloodPressureMapper bloodPressureMapper;

    @Override
    public CommonDTO recordBloodPressure(BloodPressureDTO bloodPressureDTO) {
        // 参数验证
        if (bloodPressureDTO.getElderId() == null || bloodPressureDTO.getElderId() <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (bloodPressureDTO.getSystolic() == null || bloodPressureDTO.getSystolic().intValue() <= 0) {
            return CommonDTO.error("收缩压不能为空且必须大于0");
        }

        if (bloodPressureDTO.getDiastolic() == null || bloodPressureDTO.getDiastolic().intValue() <= 0) {
            return CommonDTO.error("舒张压不能为空且必须大于0");
        }

        if (bloodPressureDTO.getMeasuredAt() == null) {
            bloodPressureDTO.setMeasuredAt(LocalDateTime.now());
        }

        // DTO转Entity
        BloodPressure bloodPressure = convertToEntity(bloodPressureDTO);

        // 插入数据
        int result = bloodPressureMapper.insert(bloodPressure);
        if (result > 0) {
            // 设置返回的recordId
            bloodPressureDTO.setRecordId(bloodPressure.getBloodId());
            return CommonDTO.success("血压记录添加成功", convertToDTO(bloodPressure));
        } else {
            return CommonDTO.error("血压记录添加失败");
        }
    }

    @Override
    public BloodPressureDTO getBloodPressureRecord(Integer recordId) {
        if (recordId == null || recordId <= 0) {
            return null;
        }

        Optional<BloodPressure> bloodPressureOpt = bloodPressureMapper.findById(recordId);
        return bloodPressureOpt.map(this::convertToDTO).orElse(null);
    }

    @Override
    public List<BloodPressureDTO> getBloodPressureRecords(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        List<BloodPressure> bloodPressures = bloodPressureMapper.findByElderId(elderId);
        return bloodPressures.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BloodPressureDTO> getBloodPressureRecordsByTimeRange(Integer elderId,
                                                                     LocalDateTime startTime,
                                                                     LocalDateTime endTime) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        if (startTime == null || endTime == null) {
            return getBloodPressureRecords(elderId);
        }

        // 确保时间范围合理
        if (startTime.isAfter(endTime)) {
            LocalDateTime temp = startTime;
            startTime = endTime;
            endTime = temp;
        }

        List<BloodPressure> bloodPressures = bloodPressureMapper.findByElderIdAndTimeRange(elderId, startTime, endTime);
        return bloodPressures.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CommonDTO updateBloodPressureRecord(Integer recordId, BloodPressureDTO bloodPressureDTO) {
        // 参数验证
        if (recordId == null || recordId <= 0) {
            return CommonDTO.error("记录ID不能为空且必须大于0");
        }

        // 检查记录是否存在
        Optional<BloodPressure> existingRecordOpt = bloodPressureMapper.findById(recordId);
        if (!existingRecordOpt.isPresent()) {
            return CommonDTO.error(404, "血压记录不存在");
        }

        BloodPressure existingRecord = existingRecordOpt.get();

        // 验证老人ID是否一致（如果提供了老人ID）
        if (bloodPressureDTO.getElderId() != null &&
                !bloodPressureDTO.getElderId().equals(existingRecord.getElderId())) {
            return CommonDTO.error("不能修改老人ID");
        }

        // 更新字段
        if (bloodPressureDTO.getSystolic() != null) {
            existingRecord.setSystolicPressure(bloodPressureDTO.getSystolic());
        }

        if (bloodPressureDTO.getDiastolic() != null) {
            existingRecord.setDiastolicPressure(bloodPressureDTO.getDiastolic());
        }

        if (bloodPressureDTO.getHeartRate() != null) {
            existingRecord.setHeartRate(bloodPressureDTO.getHeartRate());
        }

        if (StringUtils.hasText(bloodPressureDTO.getMeasurementPosition())) {
            existingRecord.setMeasurementLocation(bloodPressureDTO.getMeasurementPosition());
        }

        if (StringUtils.hasText(bloodPressureDTO.getDeviceId())) {
            existingRecord.setDeviceType(bloodPressureDTO.getDeviceId());
        }

        if (StringUtils.hasText(bloodPressureDTO.getNotes())) {
            existingRecord.setRemarks(bloodPressureDTO.getNotes());
        }

        if (bloodPressureDTO.getMeasuredAt() != null) {
            existingRecord.setMeasurementTime(bloodPressureDTO.getMeasuredAt());
        }

        // 执行更新
        int result = bloodPressureMapper.update(existingRecord);
        if (result > 0) {
            return CommonDTO.success("血压记录更新成功", convertToDTO(existingRecord));
        } else {
            return CommonDTO.error("血压记录更新失败");
        }
    }

    @Override
    public CommonDTO deleteBloodPressureRecord(Integer recordId) {
        if (recordId == null || recordId <= 0) {
            return CommonDTO.error("记录ID不能为空且必须大于0");
        }

        // 检查记录是否存在
        Optional<BloodPressure> existingRecordOpt = bloodPressureMapper.findById(recordId);
        if (!existingRecordOpt.isPresent()) {
            return CommonDTO.error(404, "血压记录不存在");
        }

        int result = bloodPressureMapper.delete(recordId);
        if (result > 0) {
            return CommonDTO.success("血压记录删除成功", null);
        } else {
            return CommonDTO.error("血压记录删除失败");
        }
    }

    @Override
    public BloodPressureDTO getBloodPressureStats(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return null;
        }

        // 获取最近7天的记录（假设getWeeklyAverage返回的是统计信息）
        // 注意：根据Mapper实现，getWeeklyAverage返回的是BloodPressureStats
        // 我们需要转换到BloodPressureDTO

        List<BloodPressure> recentRecords = getBloodPressureRecordsByTimeRange(
                elderId,
                LocalDateTime.now().minusDays(7),
                LocalDateTime.now()
        ).stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList());

        if (recentRecords.isEmpty()) {
            return createEmptyStatsDTO(elderId);
        }

        // 计算统计数据
        Double avgSystolic = recentRecords.stream()
                .mapToDouble(bp -> bp.getSystolicPressure().doubleValue())
                .average()
                .orElse(0.0);

        Double avgDiastolic = recentRecords.stream()
                .mapToDouble(bp -> bp.getDiastolicPressure().doubleValue())
                .average()
                .orElse(0.0);

        Integer maxSystolic = recentRecords.stream()
                .map(bp -> bp.getSystolicPressure().intValue())
                .max(Integer::compareTo)
                .orElse(0);

        Integer minSystolic = recentRecords.stream()
                .map(bp -> bp.getSystolicPressure().intValue())
                .min(Integer::compareTo)
                .orElse(0);

        Integer maxDiastolic = recentRecords.stream()
                .map(bp -> bp.getDiastolicPressure().intValue())
                .max(Integer::compareTo)
                .orElse(0);

        Integer minDiastolic = recentRecords.stream()
                .map(bp -> bp.getDiastolicPressure().intValue())
                .min(Integer::compareTo)
                .orElse(0);

        // 创建统计DTO
        BloodPressureDTO statsDTO = new BloodPressureDTO();
        statsDTO.setElderId(elderId);

        // 使用字段存储统计信息（可以根据需要扩展BloodPressureDTO）
        // 这里使用notes字段存储统计信息（实际项目中应该创建专门的StatsDTO）
        String statsInfo = String.format(
                "最近7天统计: 平均收缩压%.1f, 平均舒张压%.1f, 最高收缩压%d, 最低收缩压%d, 最高舒张压%d, 最低舒张压%d",
                avgSystolic, avgDiastolic, maxSystolic, minSystolic, maxDiastolic, minDiastolic
        );
        statsDTO.setNotes(statsInfo);

        // 设置一些示例数据
        statsDTO.setSystolic(BigDecimal.valueOf(avgSystolic));
        statsDTO.setDiastolic(BigDecimal.valueOf(avgDiastolic));

        // 评估健康状况
        String healthStatus = evaluateHealthStatus(avgSystolic.intValue(), avgDiastolic.intValue());
        statsDTO.setHealthStatus(healthStatus);

        return statsDTO;
    }

    @Override
    public List<BloodPressureDTO> getRecentRecords(Integer elderId, Integer limit) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        if (limit == null || limit <= 0) {
            limit = 10; // 默认返回最近10条
        }

        // 获取所有记录（按时间倒序）
        List<BloodPressure> allRecords = bloodPressureMapper.findByElderId(elderId);

        // 限制返回数量
        return allRecords.stream()
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CommonDTO getMonthlyBloodPressureStatsWithAlert(Integer elderId, Integer year, Integer month) {
        // 参数验证
        if (elderId == null || elderId <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (year == null || year <= 0) {
            year = LocalDateTime.now().getYear();
        }

        if (month == null || month < 1 || month > 12) {
            month = LocalDateTime.now().getMonthValue();
        }

        // 计算指定月份的开始和结束时间
        LocalDateTime startTime = LocalDateTime.of(year, month, 1, 0, 0, 0);
        LocalDateTime endTime = startTime.plusMonths(1).minusSeconds(1);

        // 获取该月份的血压记录
        List<BloodPressure> monthlyRecords = bloodPressureMapper.findByElderIdAndTimeRange(elderId, startTime, endTime);

        if (monthlyRecords.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("elderId", elderId);
            result.put("year", year);
            result.put("month", month);
            result.put("message", "该月份无血压记录数据");
            result.put("alerts", new ArrayList<>());
            return CommonDTO.success("查询成功，无血压记录数据", result);
        }

        // 按天分组统计
        Map<LocalDateTime, List<BloodPressure>> recordsByDay = monthlyRecords.stream()
                .collect(Collectors.groupingBy(record ->
                        record.getMeasurementTime().toLocalDate().atStartOfDay()));

        // 计算每日平均值
        List<DailyAvgPressure> dailyAverages = calculateDailyAverages(recordsByDay);

        // 检查波动并生成提醒
        List<AlertInfo> alerts = analyzePressureFluctuations(dailyAverages);

        // 计算月统计
        MonthlyPressureStats monthlyStats = calculateMonthlyStats(monthlyRecords);

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("elderId", elderId);
        result.put("year", year);
        result.put("month", month);
        result.put("monthlyStats", monthlyStats);
        result.put("dailyAverages", dailyAverages);
        result.put("alerts", alerts);
        result.put("alertCount", alerts.size());
        result.put("hasAlerts", !alerts.isEmpty());

        String message = alerts.isEmpty() ?
                "血压波动正常，无异常提醒" :
                String.format("发现%d条血压波动异常提醒", alerts.size());

        return CommonDTO.success(message, result);
    }

    /**
     * 计算每日平均血压
     */
    private List<DailyAvgPressure> calculateDailyAverages(Map<LocalDateTime, List<BloodPressure>> recordsByDay) {
        List<DailyAvgPressure> dailyAverages = new ArrayList<>();

        for (Map.Entry<LocalDateTime, List<BloodPressure>> entry : recordsByDay.entrySet()) {
            LocalDateTime date = entry.getKey();
            List<BloodPressure> dayRecords = entry.getValue();

            if (!dayRecords.isEmpty()) {
                Double avgSystolic = dayRecords.stream()
                        .mapToDouble(bp -> bp.getSystolicPressure().doubleValue())
                        .average()
                        .orElse(0.0);

                Double avgDiastolic = dayRecords.stream()
                        .mapToDouble(bp -> bp.getDiastolicPressure().doubleValue())
                        .average()
                        .orElse(0.0);

                // 计算当日血压波动范围
                Integer maxSystolic = dayRecords.stream()
                        .map(bp -> bp.getSystolicPressure().intValue())
                        .max(Integer::compareTo)
                        .orElse(0);

                Integer minSystolic = dayRecords.stream()
                        .map(bp -> bp.getSystolicPressure().intValue())
                        .min(Integer::compareTo)
                        .orElse(0);

                Integer maxDiastolic = dayRecords.stream()
                        .map(bp -> bp.getDiastolicPressure().intValue())
                        .max(Integer::compareTo)
                        .orElse(0);

                Integer minDiastolic = dayRecords.stream()
                        .map(bp -> bp.getDiastolicPressure().intValue())
                        .min(Integer::compareTo)
                        .orElse(0);

                DailyAvgPressure dailyAvg = new DailyAvgPressure();
                dailyAvg.setDate(date);
                dailyAvg.setAvgSystolic(Math.round(avgSystolic * 10.0) / 10.0); // 保留一位小数
                dailyAvg.setAvgDiastolic(Math.round(avgDiastolic * 10.0) / 10.0);
                dailyAvg.setMaxSystolic(maxSystolic);
                dailyAvg.setMinSystolic(minSystolic);
                dailyAvg.setMaxDiastolic(maxDiastolic);
                dailyAvg.setMinDiastolic(minDiastolic);
                dailyAvg.setRecordCount(dayRecords.size());

                dailyAverages.add(dailyAvg);
            }
        }

        // 按日期排序
        dailyAverages.sort(Comparator.comparing(DailyAvgPressure::getDate));

        return dailyAverages;
    }

    /**
     * 分析血压波动并生成提醒
     */
    private List<AlertInfo> analyzePressureFluctuations(List<DailyAvgPressure> dailyAverages) {
        List<AlertInfo> alerts = new ArrayList<>();

        if (dailyAverages.size() < 2) {
            return alerts; // 数据不足，无法分析波动
        }

        // 按日期排序
        dailyAverages.sort(Comparator.comparing(DailyAvgPressure::getDate));

        // 分析相邻日期的波动
        for (int i = 1; i < dailyAverages.size(); i++) {
            DailyAvgPressure previous = dailyAverages.get(i - 1);
            DailyAvgPressure current = dailyAverages.get(i);

            // 计算波动值
            double systolicDiff = current.getAvgSystolic() - previous.getAvgSystolic();
            double diastolicDiff = current.getAvgDiastolic() - previous.getAvgDiastolic();

            boolean systolicAlert = Math.abs(systolicDiff) > 15;
            boolean diastolicAlert = Math.abs(diastolicDiff) > 10;

            if (systolicAlert || diastolicAlert) {
                AlertInfo alert = new AlertInfo();
                alert.setAlertDate(current.getDate());
                alert.setPreviousDate(previous.getDate());
                alert.setSystolicFluctuation(systolicDiff);
                alert.setDiastolicFluctuation(diastolicDiff);
                alert.setPreviousSystolic(previous.getAvgSystolic());
                alert.setCurrentSystolic(current.getAvgSystolic());
                alert.setPreviousDiastolic(previous.getAvgDiastolic());
                alert.setCurrentDiastolic(current.getAvgDiastolic());
                alert.setSystolicAlert(systolicAlert);
                alert.setDiastolicAlert(diastolicAlert);

                // 生成提醒消息
                StringBuilder message = new StringBuilder();
                message.append(String.format("日期: %s", current.getDate().toLocalDate()));

                if (systolicAlert) {
                    String direction = systolicDiff > 0 ? "升高" : "降低";
                    message.append(String.format(", 收缩压%s%.1fmmHg", direction, Math.abs(systolicDiff)));
                }

                if (diastolicAlert) {
                    if (systolicAlert) {
                        message.append("且");
                    }
                    String direction = diastolicDiff > 0 ? "升高" : "降低";
                    message.append(String.format("舒张压%s%.1fmmHg", direction, Math.abs(diastolicDiff)));
                }

                message.append(String.format("。前值: %.1f/%.1f, 当前值: %.1f/%.1f",
                        previous.getAvgSystolic(), previous.getAvgDiastolic(),
                        current.getAvgSystolic(), current.getAvgDiastolic()));

                alert.setAlertMessage(message.toString());

                // 设置提醒级别
                if (Math.abs(systolicDiff) > 30 || Math.abs(diastolicDiff) > 20) {
                    alert.setAlertLevel("高危");
                    alert.setAlertColor("red");
                } else if (Math.abs(systolicDiff) > 20 || Math.abs(diastolicDiff) > 15) {
                    alert.setAlertLevel("中危");
                    alert.setAlertColor("orange");
                } else {
                    alert.setAlertLevel("关注");
                    alert.setAlertColor("yellow");
                }

                alerts.add(alert);
            }
        }

        return alerts;
    }

    /**
     * 计算月统计
     */
    private MonthlyPressureStats calculateMonthlyStats(List<BloodPressure> monthlyRecords) {
        MonthlyPressureStats stats = new MonthlyPressureStats();

        if (monthlyRecords.isEmpty()) {
            return stats;
        }

        // 计算平均值
        Double avgSystolic = monthlyRecords.stream()
                .mapToDouble(bp -> bp.getSystolicPressure().doubleValue())
                .average()
                .orElse(0.0);

        Double avgDiastolic = monthlyRecords.stream()
                .mapToDouble(bp -> bp.getDiastolicPressure().doubleValue())
                .average()
                .orElse(0.0);

        // 计算最高/最低值
        Integer maxSystolic = monthlyRecords.stream()
                .map(bp -> bp.getSystolicPressure().intValue())
                .max(Integer::compareTo)
                .orElse(0);

        Integer minSystolic = monthlyRecords.stream()
                .map(bp -> bp.getSystolicPressure().intValue())
                .min(Integer::compareTo)
                .orElse(0);

        Integer maxDiastolic = monthlyRecords.stream()
                .map(bp -> bp.getDiastolicPressure().intValue())
                .max(Integer::compareTo)
                .orElse(0);

        Integer minDiastolic = monthlyRecords.stream()
                .map(bp -> bp.getDiastolicPressure().intValue())
                .min(Integer::compareTo)
                .orElse(0);

        // 计算标准差（波动程度）
        Double systolicStdDev = calculateStdDev(
                monthlyRecords.stream().map(bp -> bp.getSystolicPressure().doubleValue()).collect(Collectors.toList()),
                avgSystolic
        );

        Double diastolicStdDev = calculateStdDev(
                monthlyRecords.stream().map(bp -> bp.getDiastolicPressure().doubleValue()).collect(Collectors.toList()),
                avgDiastolic
        );

        stats.setAvgSystolic(Math.round(avgSystolic * 10.0) / 10.0);
        stats.setAvgDiastolic(Math.round(avgDiastolic * 10.0) / 10.0);
        stats.setMaxSystolic(maxSystolic);
        stats.setMinSystolic(minSystolic);
        stats.setMaxDiastolic(maxDiastolic);
        stats.setMinDiastolic(minDiastolic);
        stats.setSystolicStdDev(Math.round(systolicStdDev * 10.0) / 10.0);
        stats.setDiastolicStdDev(Math.round(diastolicStdDev * 10.0) / 10.0);
        stats.setRecordCount(monthlyRecords.size());
        stats.setMeasurementDays(monthlyRecords.stream()
                .map(bp -> bp.getMeasurementTime().toLocalDate())
                .distinct()
                .count());

        // 评估月平均健康状况
        String healthStatus = evaluateHealthStatus(avgSystolic.intValue(), avgDiastolic.intValue());
        stats.setHealthStatus(healthStatus);

        return stats;
    }

    /**
     * 计算标准差
     */
    private Double calculateStdDev(List<Double> values, Double mean) {
        if (values.size() <= 1) {
            return 0.0;
        }

        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .sum() / (values.size() - 1);

        return Math.sqrt(variance);
    }

// 以下是需要新增的内部类

    /**
     * 每日平均血压数据类
     */
    @Data
    private static class DailyAvgPressure {
        private LocalDateTime date;
        private Double avgSystolic;
        private Double avgDiastolic;
        private Integer maxSystolic;
        private Integer minSystolic;
        private Integer maxDiastolic;
        private Integer minDiastolic;
        private Integer recordCount;
    }

    /**
     * 月统计类
     */
    @Data
    private static class MonthlyPressureStats {
        private Double avgSystolic;
        private Double avgDiastolic;
        private Integer maxSystolic;
        private Integer minSystolic;
        private Integer maxDiastolic;
        private Integer minDiastolic;
        private Double systolicStdDev;    // 收缩压标准差
        private Double diastolicStdDev;   // 舒张压标准差
        private Integer recordCount;      // 总记录数
        private Long measurementDays;     // 测量天数
        private String healthStatus;
    }

    /**
     * 提醒信息类
     */
    @Data
    private static class AlertInfo {
        private LocalDateTime alertDate;
        private LocalDateTime previousDate;
        private Double systolicFluctuation;    // 收缩压波动值
        private Double diastolicFluctuation;   // 舒张压波动值
        private Double previousSystolic;
        private Double currentSystolic;
        private Double previousDiastolic;
        private Double currentDiastolic;
        private Boolean systolicAlert;         // 收缩压是否触发提醒
        private Boolean diastolicAlert;        // 舒张压是否触发提醒
        private String alertMessage;           // 提醒消息
        private String alertLevel;             // 提醒级别：关注/中危/高危
        private String alertColor;             // 提醒颜色
    }

    /**
     * 将BloodPressureDTO转换为BloodPressure实体
     */
    private BloodPressure convertToEntity(BloodPressureDTO dto) {
        BloodPressure entity = new BloodPressure();

        // 手动映射字段（因为字段名不完全一致）
        if (dto.getRecordId() != null) {
            entity.setBloodId(dto.getRecordId());
        }

        entity.setElderId(dto.getElderId());

        if (dto.getSystolic() != null) {
            entity.setSystolicPressure(dto.getSystolic());
        }

        if (dto.getDiastolic() != null) {
            entity.setDiastolicPressure(dto.getDiastolic());
        }

        entity.setHeartRate(dto.getHeartRate());
        entity.setMeasurementLocation(dto.getMeasurementPosition());
        entity.setDeviceType(dto.getDeviceId());

        // 使用remarks字段存储healthStatus和notes
        String remarks = "";
        if (StringUtils.hasText(dto.getHealthStatus())) {
            remarks += "健康状态: " + dto.getHealthStatus() + "; ";
        }
        if (StringUtils.hasText(dto.getNotes())) {
            remarks += dto.getNotes();
        }
        entity.setRemarks(remarks.trim());

        entity.setMeasurementTime(dto.getMeasuredAt() != null ?
                dto.getMeasuredAt() : LocalDateTime.now());

        // 设置记录人（这里可以根据实际情况设置）
        entity.setRecordedBy(1); // 默认值，实际应该从登录用户获取

        return entity;
    }

    /**
     * 将BloodPressure实体转换为BloodPressureDTO
     */
    private BloodPressureDTO convertToDTO(BloodPressure entity) {
        BloodPressureDTO dto = new BloodPressureDTO();

        dto.setRecordId(entity.getBloodId());
        dto.setElderId(entity.getElderId());

        if (entity.getSystolicPressure() != null) {
            dto.setSystolic(entity.getSystolicPressure());
        }

        if (entity.getDiastolicPressure() != null) {
            dto.setDiastolic(entity.getDiastolicPressure());
        }

        dto.setHeartRate(entity.getHeartRate());
        dto.setMeasurementPosition(entity.getMeasurementLocation());
        dto.setDeviceId(entity.getDeviceType());
        dto.setMeasuredAt(entity.getMeasurementTime());
        dto.setCreatedAt(entity.getCreatedAt());

        // 解析remarks字段
        if (StringUtils.hasText(entity.getRemarks())) {
            dto.setNotes(entity.getRemarks());

            // 尝试从remarks中提取healthStatus
            if (entity.getRemarks().contains("健康状态:")) {
                String[] parts = entity.getRemarks().split("健康状态:");
                if (parts.length > 1) {
                    String healthStatusPart = parts[1].split(";")[0].trim();
                    dto.setHealthStatus(healthStatusPart);
                }
            }
        }

        return dto;
    }

    /**
     * 评估健康状况
     */
    private String evaluateHealthStatus(Integer systolic, Integer diastolic) {
        if (systolic == null || diastolic == null) {
            return "未知";
        }

        if (systolic < 90 || diastolic < 60) {
            return "低血压";
        } else if (systolic <= 120 && diastolic <= 80) {
            return "正常";
        } else if (systolic <= 139 || diastolic <= 89) {
            return "高血压前期";
        } else if (systolic <= 159 || diastolic <= 99) {
            return "高血压1级";
        } else if (systolic <= 179 || diastolic <= 109) {
            return "高血压2级";
        } else {
            return "高血压3级";
        }
    }

    /**
     * 创建空的统计DTO
     */
    private BloodPressureDTO createEmptyStatsDTO(Integer elderId) {
        BloodPressureDTO dto = new BloodPressureDTO();
        dto.setElderId(elderId);
        dto.setNotes("暂无最近7天的血压记录数据");
        dto.setHealthStatus("无数据");
        return dto;
    }
}