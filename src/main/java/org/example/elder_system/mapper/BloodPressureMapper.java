// BloodPressureMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.BloodPressure;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BloodPressureMapper extends BaseMapper<BloodPressure, Integer> {

    List<BloodPressure> findByElderId(Integer elderId);

    List<BloodPressure> findByElderIdAndTimeRange(Integer elderId, LocalDateTime startTime, LocalDateTime endTime);

    List<BloodPressure> findByRecordedBy(Integer recordedBy);

    List<BloodPressureStats> getWeeklyAverage(Integer elderId);

    interface BloodPressureStats {
        Double getAvgSystolic() throws SQLException;
        Double getAvgDiastolic() throws SQLException;
    }
}