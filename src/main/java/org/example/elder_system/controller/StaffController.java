package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.StaffService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.StaffDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @GetMapping("/{staffId}")
    public ResponseEntity<CommonDTO> getStaffInfo(@PathVariable Integer staffId) {
        return ResponseEntity.ok(staffService.getStaffInfo(staffId));
    }

    @GetMapping
    public ResponseEntity<PageDTO<StaffDTO>> getAllStaff(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(staffService.getAllStaff(pageNum, pageSize));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<StaffDTO>> getStaffByStatus(@PathVariable String status) {
        return ResponseEntity.ok(staffService.getStaffByStatus(status));
    }

    @GetMapping("/available")
    public ResponseEntity<List<StaffDTO>> getAvailableStaff() {
        return ResponseEntity.ok(staffService.getAvailableStaff());
    }

    @GetMapping("/certified")
    public ResponseEntity<List<StaffDTO>> getCertifiedStaff() {
        return ResponseEntity.ok(staffService.getCertifiedStaff());
    }

    @PutMapping("/{staffId}/status")
    public ResponseEntity<CommonDTO> updateStaffStatus(
            @PathVariable Integer staffId,
            @RequestParam String status) {
        return ResponseEntity.ok(staffService.updateStaffStatus(staffId, status));
    }

    @PutMapping("/{staffId}/rating")
    public ResponseEntity<CommonDTO> updateStaffRating(
            @PathVariable Integer staffId,
            @RequestParam Integer rating) {
        return ResponseEntity.ok(staffService.updateStaffRating(staffId, rating));
    }

    @GetMapping("/{staffId}/statistics")
    public ResponseEntity<CommonDTO> getStaffStatistics(@PathVariable Integer staffId) {
        return ResponseEntity.ok(staffService.getStaffStatistics(staffId));
    }

    @GetMapping("/search")
    public ResponseEntity<PageDTO<StaffDTO>> searchStaff(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(staffService.searchStaff(keyword, pageNum, pageSize));
    }
}
