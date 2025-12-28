package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.HealthService;
import org.example.elder_system.service.dto.BloodPressureDTO;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.HealthRecordDTO;
import org.example.elder_system.service.dto.MedicationDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping("/records/{elderId}")
    public ResponseEntity<CommonDTO> getHealthRecord(@PathVariable Integer elderId) {
        return ResponseEntity.ok(healthService.getHealthRecord(elderId));
    }

    @PostMapping("/records")
    public ResponseEntity<CommonDTO> saveHealthRecord(@RequestBody HealthRecordDTO healthRecordDTO) {
        return ResponseEntity.ok(healthService.saveHealthRecord(healthRecordDTO));
    }

    @PostMapping("/blood-pressure")
    public ResponseEntity<CommonDTO> recordBloodPressure(@RequestBody BloodPressureDTO bloodPressureDTO) {
        return ResponseEntity.ok(healthService.recordBloodPressure(bloodPressureDTO));
    }

    @GetMapping("/blood-pressure/{elderId}")
    public ResponseEntity<List<BloodPressureDTO>> getBloodPressureRecords(
            @PathVariable Integer elderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(healthService.getBloodPressureRecords(elderId, startTime, endTime));
    }

    @PostMapping("/medications")
    public ResponseEntity<CommonDTO> addMedication(@RequestBody MedicationDTO medicationDTO) {
        return ResponseEntity.ok(healthService.addMedication(medicationDTO));
    }

    @PutMapping("/medications/{medicationId}")
    public ResponseEntity<CommonDTO> updateMedication(@PathVariable Integer medicationId,
                                                       @RequestBody MedicationDTO updateDTO) {
        return ResponseEntity.ok(healthService.updateMedication(medicationId, updateDTO));
    }

    @GetMapping("/medications/{elderId}")
    public ResponseEntity<List<MedicationDTO>> getMedications(@PathVariable Integer elderId) {
        return ResponseEntity.ok(healthService.getMedications(elderId));
    }

    @GetMapping("/medications/{elderId}/active")
    public ResponseEntity<List<MedicationDTO>> getActiveMedications(@PathVariable Integer elderId) {
        return ResponseEntity.ok(healthService.getActiveMedications(elderId));
    }

    @PutMapping("/medications/{medicationId}/deactivate")
    public ResponseEntity<CommonDTO> deactivateMedication(@PathVariable Integer medicationId) {
        return ResponseEntity.ok(healthService.deactivateMedication(medicationId));
    }

    @GetMapping("/statistics/{elderId}")
    public ResponseEntity<CommonDTO> getHealthStatistics(@PathVariable Integer elderId) {
        return ResponseEntity.ok(healthService.getHealthStatistics(elderId));
    }

    @GetMapping("/blood-pressure/{elderId}/recent")
    public ResponseEntity<CommonDTO> getRecentBloodPressure(@PathVariable Integer elderId,
                                                             @RequestParam(defaultValue = "7") Integer days) {
        return ResponseEntity.ok(healthService.getRecentBloodPressure(elderId, days));
    }
}
