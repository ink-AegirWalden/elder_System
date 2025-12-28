package org.example.elder_system.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;


/**
 * 用户注册DTO
 */
@Data
public class UserRegistrationDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度至少6位")
    private String password;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "用户类型不能为空")
    private String userType; // normal, staff, admin

    // 普通用户特有字段
    private String trueName;
    private String gender;

    // 员工特有字段
    private String fullName;
    private String idCard;

    // 管理员特有字段
    private String department;
}