package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.*;
import org.example.elder_system.mapper.*;
import org.example.elder_system.service.UserService;
import org.example.elder_system.service.dto.*;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final NormalUserMapper normalUserMapper;
    private final StaffMapper staffMapper;
    private final AdministratorMapper administratorMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 用户注册
     */
    @Override
    @Transactional
    public CommonDTO register(UserRegistrationDTO registrationDTO) {
        try {
            // 参数验证
            if (registrationDTO == null) {
                return CommonDTO.error("注册信息不能为空");
            }

            // 验证用户名
            if (!StringUtils.hasText(registrationDTO.getUsername())) {
                return CommonDTO.error("用户名不能为空");
            }
            if (registrationDTO.getUsername().length() < 3 || registrationDTO.getUsername().length() > 50) {
                return CommonDTO.error("用户名长度必须在3-50个字符之间");
            }

            // 验证密码
            if (!StringUtils.hasText(registrationDTO.getPassword())) {
                return CommonDTO.error("密码不能为空");
            }
            if (registrationDTO.getPassword().length() < 6) {
                return CommonDTO.error("密码长度至少6位");
            }

            // 验证用户类型
            if (!StringUtils.hasText(registrationDTO.getUserType())) {
                return CommonDTO.error("用户类型不能为空");
            }
            if (!isValidUserType(registrationDTO.getUserType())) {
                return CommonDTO.error("用户类型无效，应为：normal, staff, admin");
            }

            // 检查用户名是否已存在
            if (userMapper.existsByUsername(registrationDTO.getUsername()) > 0) {
                return CommonDTO.error("用户名已存在");
            }

            // 检查邮箱是否已存在
            if (StringUtils.hasText(registrationDTO.getEmail()) &&
                    userMapper.existsByEmail(registrationDTO.getEmail()) > 0) {
                return CommonDTO.error("邮箱已存在");
            }

            // 检查手机号是否已存在
            if (StringUtils.hasText(registrationDTO.getPhone())) {
                // 这里需要实现手机号唯一性检查的逻辑
                // 可以根据实际情况添加手机号重复检查
            }

            // 创建用户基础信息
            User user = new User();
            user.setUsername(registrationDTO.getUsername());
            user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));
            user.setEmail(registrationDTO.getEmail());
            user.setPhone(registrationDTO.getPhone());
            user.setUserType(registrationDTO.getUserType());
            user.setIsActive(true);

            LocalDateTime now = LocalDateTime.now();
            user.setCreatedAt(now);
            user.setUpdatedAt(now);

            // 保存用户
            int userResult = userMapper.insert(user);
            if (userResult <= 0) {
                throw new RuntimeException("保存用户信息失败");
            }

            // 根据用户类型创建相应的扩展信息
            boolean extensionCreated = createUserExtension(user.getUserId(), registrationDTO);
            if (!extensionCreated) {
                throw new RuntimeException("创建用户扩展信息失败");
            }

            log.info("用户注册成功，userId: {}, username: {}, userType: {}",
                    user.getUserId(), user.getUsername(), user.getUserType());

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("username", user.getUsername());
            data.put("userType", user.getUserType());
            data.put("email", user.getEmail());
            data.put("phone", user.getPhone());
            data.put("createdAt", user.getCreatedAt());

            return CommonDTO.success("注册成功", data);
        } catch (Exception e) {
            log.error("用户注册失败", e);
            throw new RuntimeException("用户注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @Override
    public CommonDTO login(LoginDTO loginDTO) {
        try {
            // 参数验证
            if (loginDTO == null) {
                return CommonDTO.error("登录信息不能为空");
            }

            if (!StringUtils.hasText(loginDTO.getUsername())) {
                return CommonDTO.error("用户名不能为空");
            }

            if (!StringUtils.hasText(loginDTO.getPassword())) {
                return CommonDTO.error("密码不能为空");
            }

            // 查找用户
            Optional<User> userOpt = userMapper.findByUsername(loginDTO.getUsername());
            if (userOpt.isEmpty()) {
                return CommonDTO.error("用户名或密码错误");
            }

            User user = userOpt.get();

            // 检查用户状态
            if (Boolean.FALSE.equals(user.getIsActive())) {
                return CommonDTO.error("账号已被禁用，请联系管理员");
            }

            // 验证密码
            if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                return CommonDTO.error("用户名或密码错误");
            }

            // 根据用户类型获取扩展信息
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("userId", user.getUserId());
            userInfo.put("username", user.getUsername());
            userInfo.put("userType", user.getUserType());
            userInfo.put("email", user.getEmail());
            userInfo.put("phone", user.getPhone());

            // 添加扩展信息
            if ("normal".equals(user.getUserType())) {
                Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(user.getUserId());
                normalUserOpt.ifPresent(normalUser -> {
                    userInfo.put("trueName", normalUser.getTrueName());
                    userInfo.put("familyId", normalUser.getFamilyId());
                });
            } else if ("staff".equals(user.getUserType())) {
                Optional<Staff> staffOpt = staffMapper.findByUserId(user.getUserId());
                staffOpt.ifPresent(staff -> {
                    userInfo.put("fullName", staff.getFullName());
                    userInfo.put("staffId", staff.getStaffId());
                    userInfo.put("status", staff.getStatus());
                    userInfo.put("rating", staff.getRating());
                });
            } else if ("admin".equals(user.getUserType())) {
                Optional<Administrator> adminOpt = administratorMapper.findByUserId(user.getUserId());
                adminOpt.ifPresent(admin -> {
                    userInfo.put("roleLevel", admin.getRoleLevel());
                    userInfo.put("department", admin.getDepartment());
                });
            }

            log.info("用户登录成功，userId: {}, username: {}", user.getUserId(), user.getUsername());

            return CommonDTO.success("登录成功", userInfo);
        } catch (Exception e) {
            log.error("用户登录失败，username: {}", loginDTO != null ? loginDTO.getUsername() : "null", e);
            return CommonDTO.error("登录失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户信息（根据用户ID）
     */
    @Override
    public User getUserById(Integer userId) {
        try {
            if (userId == null) {
                log.warn("获取用户信息参数为空，userId: {}", userId);
                return null;
            }

            Optional<User> userOpt = userMapper.findById(userId);
            return userOpt.orElse(null);
        } catch (Exception e) {
            log.error("获取用户信息失败，userId: {}", userId, e);
            return null;
        }
    }

    /**
     * 获取用户信息（根据用户名）
     */
    @Override
    public User getUserByUsername(String username) {
        try {
            if (!StringUtils.hasText(username)) {
                log.warn("获取用户信息参数为空，username: {}", username);
                return null;
            }

            Optional<User> userOpt = userMapper.findByUsername(username);
            return userOpt.orElse(null);
        } catch (Exception e) {
            log.error("获取用户信息失败，username: {}", username, e);
            return null;
        }
    }

    /**
     * 更新用户信息
     */
    @Override
    @Transactional
    public CommonDTO updateUser(Integer userId, UserRegistrationDTO updateDTO) {
        try {
            // 参数验证
            if (userId == null) {
                return CommonDTO.error("用户ID不能为空");
            }

            if (updateDTO == null) {
                return CommonDTO.error("更新信息不能为空");
            }

            // 检查用户是否存在
            Optional<User> userOpt = userMapper.findById(userId);
            if (userOpt.isEmpty()) {
                return CommonDTO.error(404, "用户不存在");
            }

            User user = userOpt.get();

            // 验证用户名
            if (StringUtils.hasText(updateDTO.getUsername()) &&
                    !updateDTO.getUsername().equals(user.getUsername())) {
                if (updateDTO.getUsername().length() < 3 || updateDTO.getUsername().length() > 50) {
                    return CommonDTO.error("用户名长度必须在3-50个字符之间");
                }
                if (userMapper.existsByUsername(updateDTO.getUsername()) > 0) {
                    return CommonDTO.error("用户名已存在");
                }
                user.setUsername(updateDTO.getUsername());
            }

            // 更新邮箱
            if (StringUtils.hasText(updateDTO.getEmail()) &&
                    !updateDTO.getEmail().equals(user.getEmail())) {
                if (userMapper.existsByEmail(updateDTO.getEmail()) > 0) {
                    return CommonDTO.error("邮箱已存在");
                }
                user.setEmail(updateDTO.getEmail());
            }

            // 更新手机号
            if (StringUtils.hasText(updateDTO.getPhone())) {
                user.setPhone(updateDTO.getPhone());
            }

            // 更新用户类型（如果需要）
            if (StringUtils.hasText(updateDTO.getUserType()) &&
                    !updateDTO.getUserType().equals(user.getUserType())) {
                return CommonDTO.error("用户类型不能修改");
            }

            // 更新更新时间
            user.setUpdatedAt(LocalDateTime.now());

            // 更新用户信息
            int result = userMapper.update(user);
            if (result <= 0) {
                return CommonDTO.error("更新用户信息失败");
            }

            // 更新扩展信息
            updateUserExtension(userId, updateDTO);

            log.info("更新用户信息成功，userId: {}", userId);

            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("phone", user.getPhone());
            data.put("updatedAt", user.getUpdatedAt());

            return CommonDTO.success("用户信息更新成功", data);
        } catch (Exception e) {
            log.error("更新用户信息失败，userId: {}", userId, e);
            throw new RuntimeException("更新用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 删除用户（逻辑删除）
     */
    @Override
    @Transactional
    public CommonDTO deleteUser(Integer userId) {
        try {
            if (userId == null) {
                return CommonDTO.error("用户ID不能为空");
            }

            // 检查用户是否存在
            Optional<User> userOpt = userMapper.findById(userId);
            if (userOpt.isEmpty()) {
                return CommonDTO.error(404, "用户不存在");
            }

            User user = userOpt.get();

            // 执行逻辑删除
            int result = userMapper.deleteLogic(userId);
            if (result <= 0) {
                return CommonDTO.error("删除用户失败");
            }

            // 根据用户类型删除扩展信息
            deleteUserExtension(userId, user.getUserType());

            log.info("删除用户成功，userId: {}, username: {}", userId, user.getUsername());

            return CommonDTO.success("用户删除成功", null);
        } catch (Exception e) {
            log.error("删除用户失败，userId: {}", userId, e);
            throw new RuntimeException("删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 重置密码
     */
    @Override
    @Transactional
    public CommonDTO resetPassword(Integer userId, String newPassword) {
        try {
            if (userId == null) {
                return CommonDTO.error("用户ID不能为空");
            }

            if (!StringUtils.hasText(newPassword)) {
                return CommonDTO.error("新密码不能为空");
            }

            if (newPassword.length() < 6) {
                return CommonDTO.error("密码长度至少6位");
            }

            // 检查用户是否存在
            Optional<User> userOpt = userMapper.findById(userId);
            if (userOpt.isEmpty()) {
                return CommonDTO.error(404, "用户不存在");
            }

            // 加密新密码
            String encodedPassword = passwordEncoder.encode(newPassword);

            // 更新密码
            int result = userMapper.updatePassword(userId, encodedPassword);
            if (result <= 0) {
                return CommonDTO.error("重置密码失败");
            }

            log.info("重置密码成功，userId: {}", userId);

            return CommonDTO.success("密码重置成功", null);
        } catch (Exception e) {
            log.error("重置密码失败，userId: {}", userId, e);
            throw new RuntimeException("重置密码失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有用户（分页）
     */
    @Override
    public PageDTO<UserDTO> getAllUsers(Integer pageNum, Integer pageSize) {
        try {
            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            // 获取所有活跃用户
            List<User> allUsers = userMapper.findAllActive();

            // 按创建时间倒序排序
            allUsers.sort(Comparator.comparing(User::getCreatedAt).reversed());

            // 分页处理
            int total = allUsers.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<UserDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = allUsers.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取所有用户列表失败", e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 根据用户类型获取用户列表
     */
    @Override
    public List<User> getUsersByType(String userType) {
        try {
            if (!StringUtils.hasText(userType)) {
                return Collections.emptyList();
            }

            if (!isValidUserType(userType)) {
                return Collections.emptyList();
            }

            return userMapper.findByUserType(userType);
        } catch (Exception e) {
            log.error("根据用户类型获取用户列表失败，userType: {}", userType, e);
            return Collections.emptyList();
        }
    }

    /**
     * 检查用户名是否可用
     */
    @Override
    public boolean isUsernameAvailable(String username) {
        try {
            if (!StringUtils.hasText(username)) {
                return false;
            }

            return userMapper.existsByUsername(username) == 0;
        } catch (Exception e) {
            log.error("检查用户名可用性失败，username: {}", username, e);
            return false;
        }
    }

    /**
     * 检查邮箱是否可用
     */
    @Override
    public boolean isEmailAvailable(String email) {
        try {
            if (!StringUtils.hasText(email)) {
                return false;
            }

            return userMapper.existsByEmail(email) == 0;
        } catch (Exception e) {
            log.error("检查邮箱可用性失败，email: {}", email, e);
            return false;
        }
    }

    /**
     * 创建用户扩展信息
     */
    private boolean createUserExtension(Integer userId, UserRegistrationDTO registrationDTO) {
        String userType = registrationDTO.getUserType();

        try {
            if ("normal".equals(userType)) {
                // 创建普通用户
                NormalUser normalUser = new NormalUser();
                normalUser.setUserId(userId);
                normalUser.setTrueName(registrationDTO.getTrueName());
                normalUser.setGender(registrationDTO.getGender());
                normalUser.setFamilyId(0); // 默认家庭ID，可根据需要调整

                return normalUserMapper.insert(normalUser) > 0;

            } else if ("staff".equals(userType)) {
                // 创建员工
                Staff staff = new Staff();
                staff.setUserId(userId);
                staff.setFullName(registrationDTO.getFullName());
                staff.setIdCard(registrationDTO.getIdCard());
                staff.setStatus("free");
                staff.setRating(new java.math.BigDecimal("0.0"));
                staff.setRatingCount(0);
                staff.setExperienceYears(0);
                staff.setHourlyRate(new java.math.BigDecimal("0.0"));
                staff.setIsCertified(false);
                return staffMapper.insert(staff) > 0;

            } else if ("admin".equals(userType)) {
                // 创建管理员
                Administrator admin = new Administrator();
                admin.setUserId(userId);
                admin.setRoleLevel("normal");
                admin.setDepartment(registrationDTO.getDepartment());

                return administratorMapper.insert(admin) > 0;
            }

            return true;
        } catch (Exception e) {
            log.error("创建用户扩展信息失败，userId: {}, userType: {}", userId, userType, e);
            return false;
        }
    }

    /**
     * 更新用户扩展信息
     */
    private void updateUserExtension(Integer userId, UserRegistrationDTO updateDTO) {
        try {
            Optional<User> userOpt = userMapper.findById(userId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                String userType = user.getUserType();

                if ("normal".equals(userType) && StringUtils.hasText(updateDTO.getTrueName())) {
                    Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(userId);
                    if (normalUserOpt.isPresent()) {
                        NormalUser normalUser = normalUserOpt.get();
                        normalUser.setTrueName(updateDTO.getTrueName());
                        normalUser.setGender(updateDTO.getGender());
                        normalUserMapper.update(normalUser);
                    }
                } else if ("staff".equals(userType) && StringUtils.hasText(updateDTO.getFullName())) {
                    Optional<Staff> staffOpt = staffMapper.findByUserId(userId);
                    if (staffOpt.isPresent()) {
                        Staff staff = staffOpt.get();
                        staff.setFullName(updateDTO.getFullName());
                        staff.setIdCard(updateDTO.getIdCard());
                        staffMapper.update(staff);
                    }
                } else if ("admin".equals(userType) && StringUtils.hasText(updateDTO.getDepartment())) {
                    Optional<Administrator> adminOpt = administratorMapper.findByUserId(userId);
                    if (adminOpt.isPresent()) {
                        Administrator admin = adminOpt.get();
                        admin.setDepartment(updateDTO.getDepartment());
                        administratorMapper.update(admin);
                    }
                }
            }
        } catch (Exception e) {
            log.error("更新用户扩展信息失败，userId: {}", userId, e);
        }
    }

    /**
     * 删除用户扩展信息
     */
    private void deleteUserExtension(Integer userId, String userType) {
        try {
            if ("normal".equals(userType)) {
                Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(userId);
                normalUserOpt.ifPresent(normalUser -> normalUserMapper.delete(normalUser.getNuserId()));
            } else if ("staff".equals(userType)) {
                Optional<Staff> staffOpt = staffMapper.findByUserId(userId);
                staffOpt.ifPresent(staff -> staffMapper.delete(staff.getStaffId()));
            } else if ("admin".equals(userType)) {
                Optional<Administrator> adminOpt = administratorMapper.findByUserId(userId);
                adminOpt.ifPresent(admin -> administratorMapper.delete(admin.getAdministratorId()));
            }
        } catch (Exception e) {
            log.error("删除用户扩展信息失败，userId: {}, userType: {}", userId, userType, e);
        }
    }

    /**
     * 转换User为UserDTO
     */
    private UserDTO convertToDTO(User user) {
        if (user == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);

        // 设置统计信息（这里需要根据实际情况获取）
        dto.setOrderCount(0);
        dto.setServiceCount(0);
        dto.setNotificationCount(0);

        return dto;
    }

    /**
     * 验证用户类型是否有效
     */
    private boolean isValidUserType(String userType) {
        return userType.equals("normal") ||
                userType.equals("staff") ||
                userType.equals("admin");
    }
}