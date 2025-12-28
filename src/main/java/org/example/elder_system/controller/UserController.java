package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.UserService;
import org.example.elder_system.service.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<CommonDTO> register(@RequestBody UserRegistrationDTO registrationDTO) {
        return ResponseEntity.ok(userService.register(registrationDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<CommonDTO> login(@RequestBody LoginDTO loginDTO) {
        return ResponseEntity.ok(userService.login(loginDTO));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CommonDTO> getUserById(@PathVariable Integer userId) {
        return ResponseEntity.ok(CommonDTO.success(userService.getUserById(userId)));
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<CommonDTO> getUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(CommonDTO.success(userService.getUserByUsername(username)));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<CommonDTO> updateUser(@PathVariable Integer userId,
                                                 @RequestBody UserRegistrationDTO updateDTO) {
        return ResponseEntity.ok(userService.updateUser(userId, updateDTO));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<CommonDTO> deleteUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(userService.deleteUser(userId));
    }

    @PostMapping("/{userId}/reset-password")
    public ResponseEntity<CommonDTO> resetPassword(@PathVariable Integer userId,
                                                    @RequestParam String newPassword) {
        return ResponseEntity.ok(userService.resetPassword(userId, newPassword));
    }

    @GetMapping
    public ResponseEntity<PageDTO<UserDTO>> getAllUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(userService.getAllUsers(pageNum, pageSize));
    }

    @GetMapping("/type/{userType}")
    public ResponseEntity<CommonDTO> getUsersByType(@PathVariable String userType) {
        return ResponseEntity.ok(CommonDTO.success(userService.getUsersByType(userType)));
    }

    @GetMapping("/check-username")
    public ResponseEntity<CommonDTO> checkUsername(@RequestParam String username) {
        return ResponseEntity.ok(CommonDTO.success(userService.isUsernameAvailable(username)));
    }

    @GetMapping("/check-email")
    public ResponseEntity<CommonDTO> checkEmail(@RequestParam String email) {
        return ResponseEntity.ok(CommonDTO.success(userService.isEmailAvailable(email)));
    }
}
