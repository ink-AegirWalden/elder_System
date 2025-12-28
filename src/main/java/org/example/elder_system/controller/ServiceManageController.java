package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.entity.Service;
import org.example.elder_system.service.ServiceManageService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceManageController {

    private final ServiceManageService serviceManageService;

    @GetMapping("/{serviceId}")
    public ResponseEntity<CommonDTO> getService(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceManageService.getService(serviceId));
    }

    @GetMapping
    public ResponseEntity<PageDTO<Service>> getAllServices(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(serviceManageService.getAllServices(pageNum, pageSize));
    }

    @GetMapping("/tag/{tag}")
    public ResponseEntity<List<Service>> getServicesByTag(@PathVariable String tag) {
        return ResponseEntity.ok(serviceManageService.getServicesByTag(tag));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Service>> getAvailableServices() {
        return ResponseEntity.ok(serviceManageService.getAvailableServices());
    }

    @GetMapping("/name/{serviceName}")
    public ResponseEntity<Service> getServiceByName(@PathVariable String serviceName) {
        return ResponseEntity.ok(serviceManageService.getServiceByName(serviceName));
    }

    @PostMapping
    public ResponseEntity<CommonDTO> createService(@RequestBody Service service) {
        return ResponseEntity.ok(serviceManageService.createService(service));
    }

    @PutMapping("/{serviceId}")
    public ResponseEntity<CommonDTO> updateService(
            @PathVariable Integer serviceId,
            @RequestBody Service service) {
        return ResponseEntity.ok(serviceManageService.updateService(serviceId, service));
    }

    @PutMapping("/{serviceId}/deactivate")
    public ResponseEntity<CommonDTO> deactivateService(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceManageService.deactivateService(serviceId));
    }

    @PutMapping("/{serviceId}/activate")
    public ResponseEntity<CommonDTO> activateService(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceManageService.activateService(serviceId));
    }

    @DeleteMapping("/{serviceId}")
    public ResponseEntity<CommonDTO> deleteService(@PathVariable Integer serviceId) {
        return ResponseEntity.ok(serviceManageService.deleteService(serviceId));
    }
}
