package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户DTO
 */
@Data
public class UserDTO {
    private Integer userId;
    private String username;
    private String email;
    private String phone;
    private String userType;
    private Boolean isActive;
    private LocalDateTime createdAt;

    // 用户统计信息
    private Integer orderCount;
    private Integer serviceCount;
    private Integer notificationCount;
}