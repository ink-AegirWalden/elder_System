package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.BloodPressureService;
import org.example.elder_system.service.dto.BloodPressureDTO;
import org.example.elder_system.service.dto.CommonDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/blood-pressure")
@RequiredArgsConstructor
public class BloodPressureController {

    private final BloodPressureService bloodPressureService;

    @PostMapping
    public ResponseEntity<CommonDTO> recordBloodPressure(@RequestBody BloodPressureDTO bloodPressureDTO) {
        return ResponseEntity.ok(bloodPressureService.recordBloodPressure(bloodPressureDTO));
    }

    @GetMapping("/{recordId}")
    public ResponseEntity<BloodPressureDTO> getBloodPressureRecord(@PathVariable Integer recordId) {
        return ResponseEntity.ok(bloodPressureService.getBloodPressureRecord(recordId));
    }

    @GetMapping("/elder/{elderId}")
    public ResponseEntity<List<BloodPressureDTO>> getBloodPressureRecords(@PathVariable Integer elderId) {
        return ResponseEntity.ok(bloodPressureService.getBloodPressureRecords(elderId));
    }

    @GetMapping("/elder/{elderId}/timerange")
    public ResponseEntity<List<BloodPressureDTO>> getBloodPressureRecordsByTimeRange(
            @PathVariable Integer elderId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(bloodPressureService.getBloodPressureRecordsByTimeRange(elderId, startTime, endTime));
    }

    @PutMapping("/{recordId}")
    public ResponseEntity<CommonDTO> updateBloodPressureRecord(@PathVariable Integer recordId,
                                                                @RequestBody BloodPressureDTO bloodPressureDTO) {
        return ResponseEntity.ok(bloodPressureService.updateBloodPressureRecord(recordId, bloodPressureDTO));
    }

    @DeleteMapping("/{recordId}")
    public ResponseEntity<CommonDTO> deleteBloodPressureRecord(@PathVariable Integer recordId) {
        return ResponseEntity.ok(bloodPressureService.deleteBloodPressureRecord(recordId));
    }

    @GetMapping("/elder/{elderId}/stats")
    public ResponseEntity<BloodPressureDTO> getBloodPressureStats(@PathVariable Integer elderId) {
        return ResponseEntity.ok(bloodPressureService.getBloodPressureStats(elderId));
    }

    @GetMapping("/elder/{elderId}/recent")
    public ResponseEntity<List<BloodPressureDTO>> getRecentRecords(@PathVariable Integer elderId,
                                                                    @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseEntity.ok(bloodPressureService.getRecentRecords(elderId, limit));
    }

    @GetMapping("/elder/{elderId}/monthly")
    public ResponseEntity<CommonDTO> getMonthlyBloodPressureStatsWithAlert(
            @PathVariable Integer elderId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") Integer year,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getMonthValue()}") Integer month) {
        return ResponseEntity.ok(bloodPressureService.getMonthlyBloodPressureStatsWithAlert(elderId, year, month));
    }
}
