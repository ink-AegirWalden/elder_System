package org.example.elder_system.service;

import org.example.elder_system.service.dto.BloodPressureDTO;
import org.example.elder_system.service.dto.CommonDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface BloodPressureService {

    CommonDTO recordBloodPressure(BloodPressureDTO bloodPressureDTO);

    BloodPressureDTO getBloodPressureRecord(Integer recordId);

    List<BloodPressureDTO> getBloodPressureRecords(Integer elderId);

    List<BloodPressureDTO> getBloodPressureRecordsByTimeRange(Integer elderId, LocalDateTime startTime, LocalDateTime endTime);

    CommonDTO updateBloodPressureRecord(Integer recordId, BloodPressureDTO bloodPressureDTO);

    CommonDTO deleteBloodPressureRecord(Integer recordId);

    BloodPressureDTO getBloodPressureStats(Integer elderId);

    List<BloodPressureDTO> getRecentRecords(Integer elderId, Integer limit);
//统计一个月的血压波动
    CommonDTO getMonthlyBloodPressureStatsWithAlert(Integer elderId, Integer year, Integer month);
}
