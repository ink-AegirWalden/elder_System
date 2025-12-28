package org.example.elder_system.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Integer userId;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String userType;  // 直接使用字符串，不在实体类中定义枚举
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isActive;

}

