// UserService.java
package org.example.elder_system.service;


import org.example.elder_system.entity.User;
import org.example.elder_system.service.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {

    /**
     * 用户注册
     */
    CommonDTO register(UserRegistrationDTO registrationDTO);

    /**
     * 用户登录
     */
    CommonDTO login(LoginDTO loginDTO);

    /**
     * 根据ID获取用户
     */
    User getUserById(Integer userId);

    /**
     * 根据用户名获取用户
     */
    User getUserByUsername(String username);

    /**
     * 更新用户信息
     */
    CommonDTO updateUser(Integer userId, UserRegistrationDTO updateDTO);

    /**
     * 删除用户（逻辑删除）
     */
    CommonDTO deleteUser(Integer userId);

    /**
     * 重置密码
     */
    CommonDTO resetPassword(Integer userId, String newPassword);

    /**
     * 获取所有用户（分页）
     */
    PageDTO<UserDTO> getAllUsers(Integer pageNum, Integer pageSize);

    /**
     * 根据用户类型查询用户
     */
    List<User> getUsersByType(String userType);

    /**
     * 验证用户名是否可用
     */
    boolean isUsernameAvailable(String username);

    /**
     * 验证邮箱是否可用
     */
    boolean isEmailAvailable(String email);
}