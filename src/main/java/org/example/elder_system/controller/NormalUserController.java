package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.NormalUserService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.entity.NormalUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/normal-users")
@RequiredArgsConstructor
public class NormalUserController {

    private final NormalUserService normalUserService;

    @GetMapping("/{userId}")
    public ResponseEntity<CommonDTO> getNormalUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(normalUserService.getNormalUser(userId));
    }

    @GetMapping
    public ResponseEntity<PageDTO<NormalUser>> getAllNormalUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(normalUserService.getAllNormalUsers(pageNum, pageSize));
    }

    @GetMapping("/elder/{elderId}")
    public ResponseEntity<CommonDTO> getNormalUsersByElderId(@PathVariable Integer elderId) {
        return ResponseEntity.ok(CommonDTO.success(normalUserService.getNormalUsersByElderId(elderId)));
    }

    @PostMapping
    public ResponseEntity<CommonDTO> createNormalUser(@RequestBody NormalUser normalUser) {
        return ResponseEntity.ok(normalUserService.createNormalUser(normalUser));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<CommonDTO> updateNormalUser(@PathVariable Integer userId,
                                                       @RequestBody NormalUser normalUser) {
        return ResponseEntity.ok(normalUserService.updateNormalUser(userId, normalUser));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<CommonDTO> deleteNormalUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(normalUserService.deleteNormalUser(userId));
    }
}
