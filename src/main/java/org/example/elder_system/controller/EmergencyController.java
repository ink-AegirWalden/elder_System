package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.EmergencyService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.EmergencyCallDTO;
import org.example.elder_system.service.dto.EmergencyResponseDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/emergency")
@RequiredArgsConstructor
public class EmergencyController {

    private final EmergencyService emergencyService;

    @PostMapping("/calls")
    public ResponseEntity<CommonDTO> recordEmergencyCall(@RequestBody EmergencyCallDTO callDTO) {
        return ResponseEntity.ok(emergencyService.recordEmergencyCall(callDTO));
    }

    @PostMapping("/calls/{logId}/assign")
    public ResponseEntity<CommonDTO> assignEmergencyStaff(@PathVariable Integer logId,
                                                          @RequestParam Integer staffId) {
        return ResponseEntity.ok(emergencyService.assignEmergencyStaff(logId, staffId));
    }

    @PutMapping("/responses/{responseId}")
    public ResponseEntity<CommonDTO> updateEmergencyResponse(@PathVariable Integer responseId,
                                                              @RequestBody EmergencyResponseDTO updateDTO) {
        return ResponseEntity.ok(emergencyService.updateEmergencyResponse(responseId, updateDTO));
    }

    @PostMapping("/responses/{responseId}/complete")
    public ResponseEntity<CommonDTO> completeEmergencyResponse(@PathVariable Integer responseId,
                                                               @RequestParam(required = false) String remarks) {
        return ResponseEntity.ok(emergencyService.completeEmergencyResponse(responseId, remarks));
    }

    @GetMapping("/calls/{logId}")
    public ResponseEntity<CommonDTO> getEmergencyCall(@PathVariable Integer logId) {
        return ResponseEntity.ok(emergencyService.getEmergencyCall(logId));
    }

    @GetMapping("/calls/elder/{elderId}")
    public ResponseEntity<PageDTO<EmergencyCallDTO>> getEmergencyCalls(@PathVariable Integer elderId,
                                                                        @RequestParam(defaultValue = "1") Integer pageNum,
                                                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(emergencyService.getEmergencyCalls(elderId, pageNum, pageSize));
    }

    @GetMapping("/calls/recent")
    public ResponseEntity<List<EmergencyCallDTO>> getRecentEmergencyCalls(@RequestParam(defaultValue = "24") Integer hours) {
        return ResponseEntity.ok(emergencyService.getRecentEmergencyCalls(hours));
    }

    @GetMapping("/statistics")
    public ResponseEntity<CommonDTO> getEmergencyStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(emergencyService.getEmergencyStatistics(startTime, endTime));
    }

    @GetMapping("/responses/staff/{staffId}")
    public ResponseEntity<List<EmergencyResponseDTO>> getStaffResponses(@PathVariable Integer staffId) {
        return ResponseEntity.ok(emergencyService.getStaffResponses(staffId));
    }

    @GetMapping("/calls/unhandled")
    public ResponseEntity<List<EmergencyCallDTO>> getUnhandledEmergencyCalls() {
        return ResponseEntity.ok(emergencyService.getUnhandledEmergencyCalls());
    }
}
