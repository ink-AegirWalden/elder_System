// StaffScheduleMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.StaffSchedule;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffScheduleMapper extends BaseMapper<StaffSchedule, Integer> {

    List<StaffSchedule> findByStaffId(Integer staffId);

    List<StaffSchedule> findByServiceId(Integer serviceId);

    List<StaffSchedule> findByStatus(String status);

    List<StaffSchedule> findByStaffAndTimeRange(Integer staffId, LocalDateTime startTime, LocalDateTime endTime);

    List<StaffSchedule> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<StaffSchedule> findRecurringSchedules();

    int deleteByStaffId(Integer staffId);
}