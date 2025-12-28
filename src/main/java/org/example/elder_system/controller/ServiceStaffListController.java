package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.entity.ServiceStaffList;
import org.example.elder_system.service.ServiceStaffListService;
import org.example.elder_system.service.dto.CommonDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-staff")
@RequiredArgsConstructor
public class ServiceStaffListController {

    private final ServiceStaffListService serviceStaffListService;

    @PostMapping
    public ResponseEntity<CommonDTO> addServiceStaff(@RequestBody ServiceStaffList serviceStaffList) {
        return ResponseEntity.ok(serviceStaffListService.addServiceStaff(serviceStaffList));
    }

    @PutMapping
    public ResponseEntity<CommonDTO> updateServiceStaff(@RequestBody ServiceStaffList serviceStaffList) {
        return ResponseEntity.ok(serviceStaffListService.updateServiceStaff(serviceStaffList));
    }

    @DeleteMapping
    public ResponseEntity<CommonDTO> deleteServiceStaff(
            @RequestParam Integer serviceId,
            @RequestParam Integer staffId) {
        return ResponseEntity.ok(serviceStaffListService.deleteServiceStaff(serviceId, staffId));
    }

    @GetMapping
    public ResponseEntity<ServiceStaffList> getServiceStaff(
            @RequestParam Integer serviceId,
            @RequestParam Integer staffId) {
        return ResponseEntity.ok(serviceStaffListService.getServiceStaff(serviceId, staffId));
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<List<ServiceStaffList>> getStaffByServiceId(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceStaffListService.getStaffByServiceId(serviceId));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<ServiceStaffList>> getServicesByStaffId(@PathVariable Integer staffId) {
        return ResponseEntity.ok(serviceStaffListService.getServicesByStaffId(staffId));
    }

    @GetMapping("/service/{serviceId}/available")
    public ResponseEntity<List<ServiceStaffList>> getAvailableStaffByServiceId(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceStaffListService.getAvailableStaffByServiceId(serviceId));
    }

    @PutMapping("/availability")
    public ResponseEntity<CommonDTO> updateAvailabilityStatus(
            @RequestParam Integer serviceId,
            @RequestParam Integer staffId,
            @RequestParam String availabilityStatus) {
        return ResponseEntity.ok(serviceStaffListService.updateAvailabilityStatus(serviceId, staffId, availabilityStatus));
    }

    @DeleteMapping("/service/{serviceId}")
    public ResponseEntity<CommonDTO> deleteByServiceId(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceStaffListService.deleteByServiceId(serviceId));
    }

    @DeleteMapping("/staff/{staffId}")
    public ResponseEntity<CommonDTO> deleteByStaffId(@PathVariable Integer staffId) {
        return ResponseEntity.ok(serviceStaffListService.deleteByStaffId(staffId));
    }
}
