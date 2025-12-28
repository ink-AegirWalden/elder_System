package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.entity.StaffSchedule;
import org.example.elder_system.service.StaffScheduleService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class StaffScheduleController {

    private final StaffScheduleService staffScheduleService;

    @GetMapping("/{scheduleId}")
    public ResponseEntity<CommonDTO> getSchedule(@PathVariable Integer scheduleId) {
        return ResponseEntity.ok(staffScheduleService.getSchedule(scheduleId));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<PageDTO<StaffSchedule>> getSchedulesByStaffId(
            @PathVariable Integer staffId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(staffScheduleService.getSchedulesByStaffId(staffId, pageNum, pageSize));
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<PageDTO<StaffSchedule>> getSchedulesByServiceId(
            @PathVariable Integer serviceId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(staffScheduleService.getSchedulesByServiceId(serviceId, pageNum, pageSize));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<StaffSchedule>> getSchedulesByStatus(@PathVariable String status) {
        return ResponseEntity.ok(staffScheduleService.getSchedulesByStatus(status));
    }

    @GetMapping("/timerange")
    public ResponseEntity<List<StaffSchedule>> getSchedulesByTimeRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endTime) {
        return ResponseEntity.ok(staffScheduleService.getSchedulesByTimeRange(startTime, endTime));
    }

    @GetMapping("/staff/{staffId}/timerange")
    public ResponseEntity<List<StaffSchedule>> getSchedulesByStaffAndTimeRange(
            @PathVariable Integer staffId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endTime) {
        return ResponseEntity.ok(staffScheduleService.getSchedulesByStaffAndTimeRange(staffId, startTime, endTime));
    }

    @GetMapping("/recurring")
    public ResponseEntity<List<StaffSchedule>> getRecurringSchedules() {
        return ResponseEntity.ok(staffScheduleService.getRecurringSchedules());
    }

    @PostMapping
    public ResponseEntity<CommonDTO> createSchedule(@RequestBody StaffSchedule schedule) {
        return ResponseEntity.ok(staffScheduleService.createSchedule(schedule));
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<CommonDTO> updateSchedule(
            @PathVariable Integer scheduleId,
            @RequestBody StaffSchedule schedule) {
        return ResponseEntity.ok(staffScheduleService.updateSchedule(scheduleId, schedule));
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<CommonDTO> deleteSchedule(@PathVariable Integer scheduleId) {
        return ResponseEntity.ok(staffScheduleService.deleteSchedule(scheduleId));
    }

    @DeleteMapping("/staff/{staffId}")
    public ResponseEntity<CommonDTO> deleteSchedulesByStaffId(@PathVariable Integer staffId) {
        return ResponseEntity.ok(staffScheduleService.deleteSchedulesByStaffId(staffId));
    }
}
