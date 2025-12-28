package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.*;
import org.example.elder_system.mapper.*;
import org.example.elder_system.service.HealthService;
import org.example.elder_system.service.dto.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    private final HealthRecordMapper healthRecordMapper;
    private final BloodPressureMapper bloodPressureMapper;
    private final MedicationMapper medicationMapper;
    private final NormalUserMapper normalUserMapper;

    @Override
    public CommonDTO getHealthRecord(Integer elderId) {
        // 参数验证
        if (elderId == null || elderId <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(elderId);
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        // 获取健康档案
        Optional<HealthRecord> healthRecordOpt = healthRecordMapper.findByElderId(elderId);

        Map<String, Object> result = new HashMap<>();
        result.put("elderId", elderId);

        if (healthRecordOpt.isPresent()) {
            HealthRecord healthRecord = healthRecordOpt.get();
            result.put("healthRecord", convertToHealthRecordDTO(healthRecord));
            result.put("hasRecord", true);
        } else {
            result.put("healthRecord", null);
            result.put("hasRecord", false);
            result.put("message", "该老人暂无健康档案记录");
        }

        return CommonDTO.success("获取健康档案成功", result);
    }

    @Override
    @Transactional
    public CommonDTO saveHealthRecord(HealthRecordDTO healthRecordDTO) {
        // 参数验证
        if (healthRecordDTO.getElderId() == null || healthRecordDTO.getElderId() <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(healthRecordDTO.getElderId());
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        // 检查是否已存在健康档案
        boolean exists = healthRecordMapper.existsByElderId(healthRecordDTO.getElderId());

        HealthRecord healthRecord;
        if (exists) {
            // 更新现有记录
            Optional<HealthRecord> existingOpt = healthRecordMapper.findByElderId(healthRecordDTO.getElderId());
            if (!existingOpt.isPresent()) {
                return CommonDTO.error("健康档案记录异常，请重新操作");
            }

            healthRecord = existingOpt.get();
            BeanUtils.copyProperties(healthRecordDTO, healthRecord, "recordId", "createdAt");
            healthRecord.setUpdatedAt(LocalDateTime.now());

            int result = healthRecordMapper.update(healthRecord);
            if (result > 0) {
                healthRecordDTO.setRecordId(healthRecord.getHealthId());
                return CommonDTO.success("健康档案更新成功", healthRecordDTO);
            } else {
                return CommonDTO.error("健康档案更新失败");
            }
        } else {
            // 创建新记录
            healthRecord = new HealthRecord();
            BeanUtils.copyProperties(healthRecordDTO, healthRecord);
            healthRecord.setCreatedAt(LocalDateTime.now());
            healthRecord.setUpdatedAt(LocalDateTime.now());

            int result = healthRecordMapper.insert(healthRecord);
            if (result > 0) {
                healthRecordDTO.setRecordId(healthRecord.getHealthId());
                return CommonDTO.success("健康档案创建成功", healthRecordDTO);
            } else {
                return CommonDTO.error("健康档案创建失败");
            }
        }
    }

    @Override
    @Transactional
    public CommonDTO recordBloodPressure(BloodPressureDTO bloodPressureDTO) {
        // 参数验证
        if (bloodPressureDTO.getElderId() == null || bloodPressureDTO.getElderId() <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (bloodPressureDTO.getSystolic() == null ||
                bloodPressureDTO.getSystolic().compareTo(BigDecimal.ZERO) <= 0) {
            return CommonDTO.error("收缩压不能为空且必须大于0");
        }

        if (bloodPressureDTO.getDiastolic() == null ||
                bloodPressureDTO.getDiastolic().compareTo(BigDecimal.ZERO) <= 0) {
            return CommonDTO.error("舒张压不能为空且必须大于0");
        }

        // 验证收缩压和舒张压的合理性
        if (bloodPressureDTO.getSystolic().compareTo(bloodPressureDTO.getDiastolic()) <= 0) {
            return CommonDTO.error("收缩压必须大于舒张压");
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(bloodPressureDTO.getElderId());
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        // 创建血压记录
        BloodPressure bloodPressure = new BloodPressure();
        BeanUtils.copyProperties(bloodPressureDTO, bloodPressure);

        // 设置默认值
        if (bloodPressure.getMeasurementTime() == null) {
            bloodPressure.setMeasurementTime(LocalDateTime.now());
        }

        if (bloodPressure.getCreatedAt() == null) {
            bloodPressure.setCreatedAt(LocalDateTime.now());
        }

        if (!StringUtils.hasText(bloodPressure.getDeviceType())) {
            bloodPressure.setDeviceType("血压计");
        }

        // 保存血压记录
        int result = bloodPressureMapper.insert(bloodPressure);
        if (result > 0) {
            bloodPressureDTO.setRecordId(bloodPressure.getBloodId());

            // 评估血压状况
            String assessment = assessBloodPressure(
                    bloodPressureDTO.getSystolic(),
                    bloodPressureDTO.getDiastolic()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("bloodPressure", bloodPressureDTO);
            response.put("assessment", assessment);
            response.put("recommendation", getBloodPressureRecommendation(assessment));

            return CommonDTO.success("血压记录添加成功", response);
        } else {
            return CommonDTO.error("血压记录添加失败");
        }
    }

    @Override
    public List<BloodPressureDTO> getBloodPressureRecords(Integer elderId, LocalDateTime startTime, LocalDateTime endTime) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        List<BloodPressure> bloodPressures;
        if (startTime != null && endTime != null) {
            bloodPressures = bloodPressureMapper.findByElderIdAndTimeRange(elderId, startTime, endTime);
        } else {
            bloodPressures = bloodPressureMapper.findByElderId(elderId);
        }

        return bloodPressures.stream()
                .sorted((bp1, bp2) -> bp2.getMeasurementTime().compareTo(bp1.getMeasurementTime()))
                .map(this::convertToBloodPressureDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommonDTO addMedication(MedicationDTO medicationDTO) {
        // 参数验证
        if (medicationDTO.getElderId() == null || medicationDTO.getElderId() <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (!StringUtils.hasText(medicationDTO.getMedicationName())) {
            return CommonDTO.error("药品名称不能为空");
        }

        if (!StringUtils.hasText(medicationDTO.getDosage())) {
            return CommonDTO.error("剂量不能为空");
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(medicationDTO.getElderId());
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        // 创建用药记录
        Medication medication = new Medication();
        BeanUtils.copyProperties(medicationDTO, medication);

        // 设置默认值
        if (medication.getStartDate() == null) {
            medication.setStartDate(LocalDate.now());
        }

        if (medication.getIsActive() == null) {
            medication.setIsActive(true);
        }

        medication.setCreatedAt(LocalDateTime.now());
        medication.setUpdatedAt(LocalDateTime.now());

        // 保存用药记录
        int result = medicationMapper.insert(medication);
        if (result > 0) {
            medicationDTO.setMedicationId(medication.getMedicationId());
            return CommonDTO.success("用药记录添加成功", medicationDTO);
        } else {
            return CommonDTO.error("用药记录添加失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO updateMedication(Integer medicationId, MedicationDTO updateDTO) {
        // 参数验证
        if (medicationId == null || medicationId <= 0) {
            return CommonDTO.error("用药记录ID不能为空且必须大于0");
        }

        // 验证用药记录是否存在
        Optional<Medication> medicationOpt = medicationMapper.findById(medicationId);
        if (!medicationOpt.isPresent()) {
            return CommonDTO.error(404, "用药记录不存在");
        }

        Medication medication = medicationOpt.get();

        // 更新字段
        if (StringUtils.hasText(updateDTO.getMedicationName())) {
            medication.setMedicationName(updateDTO.getMedicationName());
        }

        if (StringUtils.hasText(updateDTO.getDosage())) {
            medication.setDosage(updateDTO.getDosage());
        }

        if (StringUtils.hasText(updateDTO.getFrequency())) {
            medication.setFrequency(updateDTO.getFrequency());
        }

        if (updateDTO.getStartDate() != null) {
            medication.setStartDate(updateDTO.getStartDate());
        }

        if (updateDTO.getEndDate() != null) {
            medication.setEndDate(updateDTO.getEndDate());
        }

        if (StringUtils.hasText(updateDTO.getPrescribingDoctor())) {
            medication.setPrescribingDoctor(updateDTO.getPrescribingDoctor());
        }

        if (StringUtils.hasText(updateDTO.getPharmacy())) {
            medication.setPharmacy(updateDTO.getPharmacy());
        }

        if (StringUtils.hasText(updateDTO.getRemarks())) {
            medication.setRemarks(updateDTO.getRemarks());
        }

        if (updateDTO.getIsActive() != null) {
            medication.setIsActive(updateDTO.getIsActive());
        }

        medication.setUpdatedAt(LocalDateTime.now());

        // 执行更新
        int result = medicationMapper.update(medication);
        if (result > 0) {
            return CommonDTO.success("用药记录更新成功", convertToMedicationDTO(medication));
        } else {
            return CommonDTO.error("用药记录更新失败");
        }
    }

    @Override
    public List<MedicationDTO> getMedications(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        List<Medication> medications = medicationMapper.findByElderId(elderId);
        return medications.stream()
                .sorted((m1, m2) -> m2.getStartDate().compareTo(m1.getStartDate()))
                .map(this::convertToMedicationDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicationDTO> getActiveMedications(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        List<Medication> activeMedications = medicationMapper.findActiveByElderId(elderId);
        return activeMedications.stream()
                .sorted((m1, m2) -> m2.getStartDate().compareTo(m1.getStartDate()))
                .map(this::convertToMedicationDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CommonDTO deactivateMedication(Integer medicationId) {
        if (medicationId == null || medicationId <= 0) {
            return CommonDTO.error("用药记录ID不能为空且必须大于0");
        }

        // 验证用药记录是否存在
        Optional<Medication> medicationOpt = medicationMapper.findById(medicationId);
        if (!medicationOpt.isPresent()) {
            return CommonDTO.error(404, "用药记录不存在");
        }

        Medication medication = medicationOpt.get();

        // 检查是否已停用
        if (Boolean.FALSE.equals(medication.getIsActive())) {
            return CommonDTO.error("该用药记录已停用");
        }

        // 停用药记录
        int result = medicationMapper.deactivate(medicationId);
        if (result > 0) {
            medication.setIsActive(false);
            medication.setUpdatedAt(LocalDateTime.now());
            return CommonDTO.success("用药记录已停用", convertToMedicationDTO(medication));
        } else {
            return CommonDTO.error("停用用药记录失败");
        }
    }

    @Override
    public CommonDTO getHealthStatistics(Integer elderId) {
        // 参数验证
        if (elderId == null || elderId <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(elderId);
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("elderId", elderId);

        // 获取健康档案
        Optional<HealthRecord> healthRecordOpt = healthRecordMapper.findByElderId(elderId);
        healthRecordOpt.ifPresent(record -> stats.put("healthRecord", convertToHealthRecordDTO(record)));

        // 获取最近30天的血压记录
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(30);
        List<BloodPressure> recentBloodPressures = bloodPressureMapper.findByElderIdAndTimeRange(elderId, startTime, endTime);

        // 血压统计
        if (!recentBloodPressures.isEmpty()) {
            Map<String, Object> bpStats = calculateBloodPressureStats(recentBloodPressures);
            stats.put("bloodPressureStats", bpStats);
        }

        // 获取活跃用药记录
        List<Medication> activeMedications = medicationMapper.findActiveByElderId(elderId);
        stats.put("activeMedicationCount", activeMedications.size());

        // 获取所有用药记录
        List<Medication> allMedications = medicationMapper.findByElderId(elderId);
        stats.put("totalMedicationCount", allMedications.size());

        // 计算总体健康评分
        int healthScore = calculateHealthScore(healthRecordOpt.orElse(null), recentBloodPressures, activeMedications);
        stats.put("healthScore", healthScore);
        stats.put("healthLevel", getHealthLevel(healthScore));

        // 生成健康建议
        List<String> recommendations = generateHealthRecommendations(
                healthRecordOpt.orElse(null),
                recentBloodPressures,
                activeMedications
        );
        stats.put("recommendations", recommendations);

        return CommonDTO.success("获取健康统计信息成功", stats);
    }

    @Override
    public CommonDTO getRecentBloodPressure(Integer elderId, Integer days) {
        // 参数验证
        if (elderId == null || elderId <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (days == null || days <= 0) {
            days = 7; // 默认最近7天
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(elderId);
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(days);

        List<BloodPressure> bloodPressures = bloodPressureMapper.findByElderIdAndTimeRange(elderId, startTime, endTime);

        Map<String, Object> result = new HashMap<>();
        result.put("elderId", elderId);
        result.put("days", days);
        result.put("startTime", startTime);
        result.put("endTime", endTime);
        result.put("recordCount", bloodPressures.size());

        if (!bloodPressures.isEmpty()) {
            // 转换DTO
            List<BloodPressureDTO> bpDTOs = bloodPressures.stream()
                    .sorted((bp1, bp2) -> bp2.getMeasurementTime().compareTo(bp1.getMeasurementTime()))
                    .map(this::convertToBloodPressureDTO)
                    .collect(Collectors.toList());
            result.put("bloodPressures", bpDTOs);

            // 计算统计数据
            Map<String, Object> stats = calculateBloodPressureStats(bloodPressures);
            result.put("stats", stats);

            // 生成趋势分析
            String trend = analyzeBloodPressureTrend(bloodPressures);
            result.put("trendAnalysis", trend);
        } else {
            result.put("message", String.format("最近%d天没有血压记录", days));
        }

        return CommonDTO.success("获取近期血压记录成功", result);
    }

    // 辅助方法

    /**
     * 将HealthRecord转换为HealthRecordDTO
     */
    private HealthRecordDTO convertToHealthRecordDTO(HealthRecord healthRecord) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(healthRecord, dto);
        return dto;
    }

    /**
     * 将BloodPressure转换为BloodPressureDTO
     */
    private BloodPressureDTO convertToBloodPressureDTO(BloodPressure bloodPressure) {
        BloodPressureDTO dto = new BloodPressureDTO();
        BeanUtils.copyProperties(bloodPressure, dto);
        return dto;
    }

    /**
     * 将Medication转换为MedicationDTO
     */
    private MedicationDTO convertToMedicationDTO(Medication medication) {
        MedicationDTO dto = new MedicationDTO();
        BeanUtils.copyProperties(medication, dto);
        return dto;
    }

    /**
     * 评估血压状况
     */
    private String assessBloodPressure(BigDecimal systolic, BigDecimal diastolic) {
        int sys = systolic.intValue();
        int dia = diastolic.intValue();

        if (sys < 90 || dia < 60) {
            return "低血压";
        } else if (sys <= 120 && dia <= 80) {
            return "正常";
        } else if (sys <= 139 || dia <= 89) {
            return "高血压前期";
        } else if (sys <= 159 || dia <= 99) {
            return "高血压1级";
        } else if (sys <= 179 || dia <= 109) {
            return "高血压2级";
        } else {
            return "高血压3级";
        }
    }

    /**
     * 获取血压建议
     */
    private String getBloodPressureRecommendation(String assessment) {
        switch (assessment) {
            case "低血压":
                return "建议适当增加盐分摄入，多喝水，避免突然站起，注意休息。";
            case "正常":
                return "血压正常，请继续保持健康生活方式。";
            case "高血压前期":
                return "请注意饮食控制，减少盐分摄入，适当运动，定期监测血压。";
            case "高血压1级":
                return "建议就医咨询，可能需要药物治疗，同时注意生活方式调整。";
            case "高血压2级":
                return "请立即就医，需要药物治疗，严格控制饮食和生活方式。";
            case "高血压3级":
                return "紧急情况，请立即就医，需要紧急治疗。";
            default:
                return "请咨询医生获取专业建议。";
        }
    }

    /**
     * 计算血压统计
     */
    private Map<String, Object> calculateBloodPressureStats(List<BloodPressure> bloodPressures) {
        Map<String, Object> stats = new HashMap<>();

        if (bloodPressures.isEmpty()) {
            return stats;
        }

        // 收缩压统计
        BigDecimal avgSystolic = bloodPressures.stream()
                .map(BloodPressure::getSystolicPressure)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(bloodPressures.size()), 2, RoundingMode.HALF_UP);

        BigDecimal maxSystolic = bloodPressures.stream()
                .map(BloodPressure::getSystolicPressure)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal minSystolic = bloodPressures.stream()
                .map(BloodPressure::getSystolicPressure)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        // 舒张压统计
        BigDecimal avgDiastolic = bloodPressures.stream()
                .map(BloodPressure::getDiastolicPressure)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(bloodPressures.size()), 2, RoundingMode.HALF_UP);

        BigDecimal maxDiastolic = bloodPressures.stream()
                .map(BloodPressure::getDiastolicPressure)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal minDiastolic = bloodPressures.stream()
                .map(BloodPressure::getDiastolicPressure)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        stats.put("avgSystolic", avgSystolic);
        stats.put("maxSystolic", maxSystolic);
        stats.put("minSystolic", minSystolic);
        stats.put("avgDiastolic", avgDiastolic);
        stats.put("maxDiastolic", maxDiastolic);
        stats.put("minDiastolic", minDiastolic);
        stats.put("recordCount", bloodPressures.size());

        // 评估平均血压状况
        String avgAssessment = assessBloodPressure(avgSystolic, avgDiastolic);
        stats.put("assessment", avgAssessment);

        return stats;
    }

    /**
     * 计算健康评分
     */
    private int calculateHealthScore(HealthRecord healthRecord, List<BloodPressure> bloodPressures, List<Medication> activeMedications) {
        int score = 80; // 基础分

        // 血压评分（占40%）
        if (!bloodPressures.isEmpty()) {
            BigDecimal avgSystolic = bloodPressures.stream()
                    .map(BloodPressure::getSystolicPressure)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(bloodPressures.size()), 2, RoundingMode.HALF_UP);

            BigDecimal avgDiastolic = bloodPressures.stream()
                    .map(BloodPressure::getDiastolicPressure)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(bloodPressures.size()), 2, RoundingMode.HALF_UP);

            String assessment = assessBloodPressure(avgSystolic, avgDiastolic);

            switch (assessment) {
                case "正常":
                    score += 20;
                    break;
                case "高血压前期":
                    score -= 10;
                    break;
                case "高血压1级":
                    score -= 20;
                    break;
                case "高血压2级":
                    score -= 30;
                    break;
                case "高血压3级":
                    score -= 40;
                    break;
                case "低血压":
                    score -= 10;
                    break;
            }
        }

        // 慢性病评分（占30%）
        if (healthRecord != null && StringUtils.hasText(healthRecord.getChronicDiseases())) {
            String[] diseases = healthRecord.getChronicDiseases().split(",");
            score -= diseases.length * 5; // 每种慢性病扣5分
        }

        // 用药评分（占30%）
        if (!activeMedications.isEmpty()) {
            score -= Math.min(activeMedications.size() * 3, 30); // 每种用药扣3分，最多扣30分
        }

        // 确保分数在0-100之间
        return Math.max(0, Math.min(100, score));
    }

    /**
     * 获取健康等级
     */
    private String getHealthLevel(int score) {
        if (score >= 90) return "优秀";
        if (score >= 80) return "良好";
        if (score >= 70) return "一般";
        if (score >= 60) return "关注";
        return "需关注";
    }

    /**
     * 生成健康建议
     */
    private List<String> generateHealthRecommendations(HealthRecord healthRecord,
                                                       List<BloodPressure> bloodPressures,
                                                       List<Medication> activeMedications) {
        List<String> recommendations = new ArrayList<>();

        // 血压建议
        if (!bloodPressures.isEmpty()) {
            BigDecimal avgSystolic = bloodPressures.stream()
                    .map(BloodPressure::getSystolicPressure)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(bloodPressures.size()), 2, RoundingMode.HALF_UP);

            BigDecimal avgDiastolic = bloodPressures.stream()
                    .map(BloodPressure::getDiastolicPressure)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(bloodPressures.size()), 2, RoundingMode.HALF_UP);

            String assessment = assessBloodPressure(avgSystolic, avgDiastolic);
            String recommendation = getBloodPressureRecommendation(assessment);
            recommendations.add(recommendation);
        }

        // 用药提醒
        if (!activeMedications.isEmpty()) {
            recommendations.add(String.format("当前有%d种用药，请按时服药。", activeMedications.size()));
        }

        // 定期检查提醒
        if (healthRecord != null && healthRecord.getLastCheckupDate() != null) {
            long monthsSinceLastCheckup = ChronoUnit.MONTHS.between(
                    healthRecord.getLastCheckupDate(), LocalDateTime.now()
            );
            if (monthsSinceLastCheckup >= 6) {
                recommendations.add("距离上次体检已超过6个月，建议进行定期体检。");
            }
        } else {
            recommendations.add("建议每年进行一次全面体检。");
        }



        return recommendations;
    }

    /**
     * 分析血压趋势
     */
    private String analyzeBloodPressureTrend(List<BloodPressure> bloodPressures) {
        if (bloodPressures.size() < 3) {
            return "数据不足，无法分析趋势。建议增加测量频率。";
        }

        // 按时间排序
        List<BloodPressure> sorted = bloodPressures.stream()
                .sorted((bp1, bp2) -> bp1.getMeasurementTime().compareTo(bp2.getMeasurementTime()))
                .collect(Collectors.toList());

        // 计算趋势
        BloodPressure first = sorted.get(0);
        BloodPressure last = sorted.get(sorted.size() - 1);

        BigDecimal systolicChange = last.getSystolicPressure().subtract(first.getSystolicPressure());
        BigDecimal diastolicChange = last.getDiastolicPressure().subtract(first.getDiastolicPressure());

        StringBuilder trend = new StringBuilder();
        trend.append("血压趋势分析：");

        if (systolicChange.compareTo(BigDecimal.ZERO) > 0) {
            trend.append(String.format("收缩压上升%.1fmmHg，", systolicChange));
        } else if (systolicChange.compareTo(BigDecimal.ZERO) < 0) {
            trend.append(String.format("收缩压下降%.1fmmHg，", systolicChange.abs()));
        } else {
            trend.append("收缩压稳定，");
        }

        if (diastolicChange.compareTo(BigDecimal.ZERO) > 0) {
            trend.append(String.format("舒张压上升%.1fmmHg。", diastolicChange));
        } else if (diastolicChange.compareTo(BigDecimal.ZERO) < 0) {
            trend.append(String.format("舒张压下降%.1fmmHg。", diastolicChange.abs()));
        } else {
            trend.append("舒张压稳定。");
        }

        // 整体评估
        if (systolicChange.abs().compareTo(new BigDecimal("10")) > 0 ||
                diastolicChange.abs().compareTo(new BigDecimal("5")) > 0) {
            trend.append("血压波动较大，请关注。");
        } else {
            trend.append("血压相对稳定。");
        }

        return trend.toString();
    }
}