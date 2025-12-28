// EmergencyCallLogMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.EmergencyCallLog;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmergencyCallLogMapper extends BaseMapper<EmergencyCallLog, Integer> {

    List<EmergencyCallLog> findByElderId(Integer elderId);

    List<EmergencyCallLog> findByEmergencyLevel(String emergencyLevel);

    List<EmergencyCallLog> findByHandledBy(Integer handledBy);

    List<EmergencyCallLog> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    int countRecentCallsByElderId(Integer elderId);
}