package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.AdministratorService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.entity.Administrator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/administrators")
@RequiredArgsConstructor
public class AdministratorController {

    private final AdministratorService administratorService;

    @GetMapping("/{administratorId}")
    public ResponseEntity<CommonDTO> getAdministrator(@PathVariable Integer administratorId) {
        return ResponseEntity.ok(administratorService.getAdministrator(administratorId));
    }

    @GetMapping
    public ResponseEntity<PageDTO<Administrator>> getAllAdministrators(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(administratorService.getAllAdministrators(pageNum, pageSize));
    }

    @PostMapping
    public ResponseEntity<CommonDTO> createAdministrator(@RequestBody Administrator administrator) {
        return ResponseEntity.ok(administratorService.createAdministrator(administrator));
    }

    @PutMapping("/{administratorId}")
    public ResponseEntity<CommonDTO> updateAdministrator(@PathVariable Integer administratorId,
                                                          @RequestBody Administrator administrator) {
        return ResponseEntity.ok(administratorService.updateAdministrator(administratorId, administrator));
    }

    @DeleteMapping("/{administratorId}")
    public ResponseEntity<CommonDTO> deleteAdministrator(@PathVariable Integer administratorId) {
        return ResponseEntity.ok(administratorService.deleteAdministrator(administratorId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<CommonDTO> getAdministratorByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(administratorService.getAdministratorByUserId(userId));
    }

    @GetMapping("/role-level/{roleLevel}")
    public ResponseEntity<CommonDTO> getAdministratorsByRoleLevel(@PathVariable String roleLevel) {
        return ResponseEntity.ok(CommonDTO.success(administratorService.getAdministratorsByRoleLevel(roleLevel)));
    }

    @GetMapping("/{administratorId}/check-permission")
    public ResponseEntity<CommonDTO> checkAdminPermission(@PathVariable Integer administratorId,
                                                           @RequestParam String permission) {
        return ResponseEntity.ok(administratorService.checkAdminPermission(administratorId, permission));
    }

    @GetMapping("/{administratorId}/dashboard")
    public ResponseEntity<CommonDTO> getAdminDashboardData(@PathVariable Integer administratorId) {
        return ResponseEntity.ok(administratorService.getAdminDashboardData(administratorId));
    }
}
