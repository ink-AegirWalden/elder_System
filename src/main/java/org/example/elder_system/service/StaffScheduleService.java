package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface StaffScheduleService {

    CommonDTO getSchedule(Integer scheduleId);

    PageDTO<org.example.elder_system.entity.StaffSchedule> getSchedulesByStaffId(Integer staffId, Integer pageNum, Integer pageSize);

    PageDTO<org.example.elder_system.entity.StaffSchedule> getSchedulesByServiceId(Integer serviceId, Integer pageNum, Integer pageSize);

    List<org.example.elder_system.entity.StaffSchedule> getSchedulesByStatus(String status);

    List<org.example.elder_system.entity.StaffSchedule> getSchedulesByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<org.example.elder_system.entity.StaffSchedule> getSchedulesByStaffAndTimeRange(Integer staffId, LocalDateTime startTime, LocalDateTime endTime);

    List<org.example.elder_system.entity.StaffSchedule> getRecurringSchedules();

    CommonDTO createSchedule(org.example.elder_system.entity.StaffSchedule schedule);

    CommonDTO updateSchedule(Integer scheduleId, org.example.elder_system.entity.StaffSchedule schedule);

    CommonDTO deleteSchedule(Integer scheduleId);

    CommonDTO deleteSchedulesByStaffId(Integer staffId);
}
