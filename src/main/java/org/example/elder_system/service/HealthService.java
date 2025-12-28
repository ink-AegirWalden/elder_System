// HealthService.java
package org.example.elder_system.service;

import org.example.elder_system.service.dto.BloodPressureDTO;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.HealthRecordDTO;
import org.example.elder_system.service.dto.MedicationDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface HealthService {

    /**
     * 获取健康档案
     */
    CommonDTO getHealthRecord(Integer elderId);

    /**
     * 创建/更新健康档案
     */
    CommonDTO saveHealthRecord(HealthRecordDTO healthRecordDTO);

    /**
     * 记录血压
     */
    CommonDTO recordBloodPressure(BloodPressureDTO bloodPressureDTO);

    /**
     * 获取血压记录
     */
    List<BloodPressureDTO> getBloodPressureRecords(Integer elderId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 添加用药记录
     */
    CommonDTO addMedication(MedicationDTO medicationDTO);

    /**
     * 更新用药记录
     */
    CommonDTO updateMedication(Integer medicationId, MedicationDTO updateDTO);

    /**
     * 获取用药记录
     */
    List<MedicationDTO> getMedications(Integer elderId);

    /**
     * 获取当前用药
     */
    List<MedicationDTO> getActiveMedications(Integer elderId);

    /**
     * 停用用药
     */
    CommonDTO deactivateMedication(Integer medicationId);

    /**
     * 获取健康统计
     */
    CommonDTO getHealthStatistics(Integer elderId);

    /**
     * 获取最近的血压记录
     */
    CommonDTO getRecentBloodPressure(Integer elderId, Integer days);
}