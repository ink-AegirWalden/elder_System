package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.ServiceRequestService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.ServiceRequestDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/service-requests")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    @PostMapping
    public ResponseEntity<CommonDTO> createServiceRequest(@RequestBody ServiceRequestDTO requestDTO) {
        return ResponseEntity.ok(serviceRequestService.createServiceRequest(requestDTO));
    }

    @PutMapping("/{requestId}")
    public ResponseEntity<CommonDTO> updateServiceRequest(
            @PathVariable Integer requestId,
            @RequestBody ServiceRequestDTO updateDTO) {
        return ResponseEntity.ok(serviceRequestService.updateServiceRequest(requestId, updateDTO));
    }

    @PostMapping("/{requestId}/cancel")
    public ResponseEntity<CommonDTO> cancelServiceRequest(
            @PathVariable Integer requestId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(serviceRequestService.cancelServiceRequest(requestId, reason));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<CommonDTO> getServiceRequest(@PathVariable Integer requestId) {
        return ResponseEntity.ok(serviceRequestService.getServiceRequest(requestId));
    }

    @GetMapping("/user/{submitId}")
    public ResponseEntity<PageDTO<ServiceRequestDTO>> getUserRequests(
            @PathVariable Integer submitId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(serviceRequestService.getUserRequests(submitId, pageNum, pageSize));
    }

    @GetMapping("/elder/{elderId}")
    public ResponseEntity<PageDTO<ServiceRequestDTO>> getElderRequests(
            @PathVariable Integer elderId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(serviceRequestService.getElderRequests(elderId, pageNum, pageSize));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ServiceRequestDTO>> getRequestsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(serviceRequestService.getRequestsByStatus(status));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<ServiceRequestDTO>> getRequestsByType(@PathVariable String type) {
        return ResponseEntity.ok(serviceRequestService.getRequestsByType(type));
    }

    @PostMapping("/{requestId}/assign-staff")
    public ResponseEntity<CommonDTO> assignStaff(
            @PathVariable Integer requestId,
            @RequestParam Integer staffId) {
        return ResponseEntity.ok(serviceRequestService.assignStaff(requestId, staffId));
    }

    @PutMapping("/{requestId}/status")
    public ResponseEntity<CommonDTO> updateRequestStatus(
            @PathVariable Integer requestId,
            @RequestParam String status) {
        return ResponseEntity.ok(serviceRequestService.updateRequestStatus(requestId, status));
    }

    @PostMapping("/{requestId}/complete")
    public ResponseEntity<CommonDTO> completeRequest(
            @PathVariable Integer requestId,
            @RequestParam(required = false) String remarks) {
        return ResponseEntity.ok(serviceRequestService.completeRequest(requestId, remarks));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ServiceRequestDTO>> getPendingRequests() {
        return ResponseEntity.ok(serviceRequestService.getPendingRequests());
    }

    @GetMapping("/search")
    public ResponseEntity<PageDTO<ServiceRequestDTO>> searchRequests(
            @RequestParam String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(serviceRequestService.searchRequests(keyword, status, startTime, endTime, pageNum, pageSize));
    }
}
