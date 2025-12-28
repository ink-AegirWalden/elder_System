package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.NormalUser;
import org.example.elder_system.entity.User;
import org.example.elder_system.mapper.FamilyMapper;
import org.example.elder_system.mapper.NormalUserMapper;
import org.example.elder_system.mapper.UserMapper;
import org.example.elder_system.service.NormalUserService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.UserDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NormalUserServiceImpl implements NormalUserService {

    private final NormalUserMapper normalUserMapper;
    private final UserMapper userMapper;
    private final FamilyMapper familyMapper;

    @Override
    public CommonDTO getNormalUser(Integer userId) {
        // 参数验证
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 获取用户基础信息
        Optional<User> userOpt = userMapper.findById(userId);
        if (!userOpt.isPresent()) {
            return CommonDTO.error(404, "用户不存在");
        }

        User user = userOpt.get();

        // 验证是否是普通用户
        if (!"normal".equals(user.getUserType())) {
            return CommonDTO.error("该用户不是普通用户类型");
        }

        // 获取普通用户详细信息
        Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(userId);
        if (!normalUserOpt.isPresent()) {
            // 如果用户存在但没有详细信息，可以创建空的详细信息
            NormalUser normalUser = new NormalUser();
            normalUser.setUserId(userId);
            return CommonDTO.success("获取用户信息成功", buildUserResponse(user, normalUser));
        }

        NormalUser normalUser = normalUserOpt.get();

        // 获取家庭成员信息
        List<Map<String, Object>> familyMembers = getFamilyMembers(userId);

        // 构建返回数据
        Map<String, Object> result = buildUserResponse(user, normalUser);
        result.put("familyMembers", familyMembers);
        result.put("familyCount", familyMembers.size());

        return CommonDTO.success("获取普通用户信息成功", result);
    }

    @Override
    public PageDTO<NormalUser> getAllNormalUsers(Integer pageNum, Integer pageSize) {
        // 设置默认值
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 获取所有普通用户
        List<User> allNormalUsers = userMapper.findByUserType("normal");

        // 获取用户详细信息
        List<NormalUser> normalUsers = new ArrayList<>();
        for (User user : allNormalUsers) {
            normalUserMapper.findByUserId(user.getUserId())
                    .ifPresent(normalUsers::add);
        }

        // 计算分页
        int total = normalUsers.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        int startIndex = Math.min(offset, total);
        int endIndex = Math.min(startIndex + pageSize, total);

        // 获取分页数据
        List<NormalUser> pageList;
        if (startIndex < total) {
            pageList = normalUsers.subList(startIndex, endIndex);
        } else {
            pageList = new ArrayList<>();
        }

        return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
    }

    @Override
    public List<NormalUser> getNormalUsersByElderId(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return new ArrayList<>();
        }

        // 通过家庭关系获取关联的普通用户
        List<org.example.elder_system.entity.Family> familyRelations = familyMapper.findByElderId(elderId);

        List<NormalUser> normalUsers = new ArrayList<>();
        for (org.example.elder_system.entity.Family relation : familyRelations) {
            normalUserMapper.findByUserId(relation.getMemberId())
                    .ifPresent(normalUsers::add);
        }

        return normalUsers;
    }

    @Override
    @Transactional
    public CommonDTO createNormalUser(NormalUser normalUser) {
        // 参数验证
        if (normalUser.getUserId() == null || normalUser.getUserId() <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 验证用户是否存在且是普通用户类型
        Optional<User> userOpt = userMapper.findById(normalUser.getUserId());
        if (!userOpt.isPresent()) {
            return CommonDTO.error(404, "用户不存在");
        }

        User user = userOpt.get();
        if (!"normal".equals(user.getUserType())) {
            return CommonDTO.error("该用户不是普通用户类型");
        }

        // 检查是否已存在普通用户详细信息
        Optional<NormalUser> existingOpt = normalUserMapper.findByUserId(normalUser.getUserId());
        if (existingOpt.isPresent()) {
            return CommonDTO.error("该用户已存在详细信息，请使用更新操作");
        }

        // 验证必要字段
        if (!StringUtils.hasText(normalUser.getTrueName())) {
            return CommonDTO.error("真实姓名不能为空");
        }

        // 设置默认值
        if (normalUser.getCreatedAt() == null) {
            normalUser.setCreatedAt(LocalDateTime.now());
        }

        normalUser.setUpdatedAt(LocalDateTime.now());

        // 保存普通用户详细信息
        int result = normalUserMapper.insert(normalUser);
        if (result > 0) {
            // 获取完整的用户信息
            userOpt = userMapper.findById(normalUser.getUserId());
            normalUser = normalUserMapper.findByUserId(normalUser.getUserId())
                    .orElse(normalUser);

            Map<String, Object> response = new HashMap<>();
            response.put("user", convertToUserDTO(userOpt.get()));
            response.put("normalUser", normalUser);

            return CommonDTO.success("创建普通用户详细信息成功", response);
        } else {
            return CommonDTO.error("创建普通用户详细信息失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO updateNormalUser(Integer userId, NormalUser normalUser) {
        // 参数验证
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 验证用户是否存在
        Optional<User> userOpt = userMapper.findById(userId);
        if (!userOpt.isPresent()) {
            return CommonDTO.error(404, "用户不存在");
        }

        // 验证普通用户详细信息是否存在
        Optional<NormalUser> existingOpt = normalUserMapper.findByUserId(userId);
        if (!existingOpt.isPresent()) {
            return CommonDTO.error(404, "普通用户详细信息不存在");
        }

        NormalUser existingUser = existingOpt.get();

        // 验证不能修改用户ID
        if (normalUser.getUserId() != null && !normalUser.getUserId().equals(userId)) {
            return CommonDTO.error("不能修改用户ID");
        }

        // 更新字段
        if (StringUtils.hasText(normalUser.getTrueName())) {
            existingUser.setTrueName(normalUser.getTrueName());
        }

        if (normalUser.getFamilyId() != null) {
            existingUser.setFamilyId(normalUser.getFamilyId());
        }

        if (StringUtils.hasText(normalUser.getAddress())) {
            existingUser.setAddress(normalUser.getAddress());
        }

        if (StringUtils.hasText(normalUser.getCallPreference())) {
            existingUser.setCallPreference(normalUser.getCallPreference());
        }

        if (StringUtils.hasText(normalUser.getEmergencyContact1())) {
            existingUser.setEmergencyContact1(normalUser.getEmergencyContact1());
        }

        if (StringUtils.hasText(normalUser.getEmergencyContact2())) {
            existingUser.setEmergencyContact2(normalUser.getEmergencyContact2());
        }

        if (StringUtils.hasText(normalUser.getEmergencyContact3())) {
            existingUser.setEmergencyContact3(normalUser.getEmergencyContact3());
        }

        if (normalUser.getBirthDate() != null) {
            existingUser.setBirthDate(normalUser.getBirthDate());
        }

        if (StringUtils.hasText(normalUser.getGender())) {
            existingUser.setGender(normalUser.getGender());
        }

        existingUser.setUpdatedAt(LocalDateTime.now());

        // 执行更新
        int result = normalUserMapper.update(existingUser);
        if (result > 0) {
            return CommonDTO.success("更新普通用户信息成功", existingUser);
        } else {
            return CommonDTO.error("更新普通用户信息失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO deleteNormalUser(Integer userId) {
        // 参数验证
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 验证用户是否存在
        Optional<User> userOpt = userMapper.findById(userId);
        if (!userOpt.isPresent()) {
            return CommonDTO.error(404, "用户不存在");
        }

        // 验证普通用户详细信息是否存在
        Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(userId);
        if (!normalUserOpt.isPresent()) {
            return CommonDTO.error(404, "普通用户详细信息不存在");
        }

        // 检查是否有家庭关系
        List<org.example.elder_system.entity.Family> familyRelations = familyMapper.findByMemberId(userId);
        if (!familyRelations.isEmpty()) {
            return CommonDTO.error("该用户存在家庭关系，无法删除。请先解除所有家庭关系。");
        }

        // 删除普通用户详细信息
        int result = normalUserMapper.delete(normalUserOpt.get().getNuserId());
        if (result > 0) {
            return CommonDTO.success("删除普通用户详细信息成功", null);
        } else {
            return CommonDTO.error("删除普通用户详细信息失败");
        }
    }

    // 辅助方法

    /**
     * 构建用户响应数据
     */
    private Map<String, Object> buildUserResponse(User user, NormalUser normalUser) {
        Map<String, Object> result = new HashMap<>();

        // 添加用户基础信息
        UserDTO userDTO = convertToUserDTO(user);
        result.put("user", userDTO);

        // 添加普通用户详细信息
        result.put("normalUser", normalUser);

        // 计算年龄（如果有出生日期）
        if (normalUser.getBirthDate() != null) {
            int age = calculateAge(normalUser.getBirthDate());
            result.put("age", age);
        }

        // 获取紧急联系人信息
        Map<String, String> emergencyContacts = new HashMap<>();
        if (StringUtils.hasText(normalUser.getEmergencyContact1())) {
            emergencyContacts.put("contact1", normalUser.getEmergencyContact1());
        }
        if (StringUtils.hasText(normalUser.getEmergencyContact2())) {
            emergencyContacts.put("contact2", normalUser.getEmergencyContact2());
        }
        if (StringUtils.hasText(normalUser.getEmergencyContact3())) {
            emergencyContacts.put("contact3", normalUser.getEmergencyContact3());
        }
        result.put("emergencyContacts", emergencyContacts);

        return result;
    }

    /**
     * 获取家庭成员信息
     */
    private List<Map<String, Object>> getFamilyMembers(Integer userId) {
        List<org.example.elder_system.entity.Family> familyRelations = familyMapper.findByMemberId(userId);

        return familyRelations.stream().map(relation -> {
            Map<String, Object> memberInfo = new HashMap<>();
            memberInfo.put("familyId", relation.getFamilyId());
            memberInfo.put("elderId", relation.getElderId());
            memberInfo.put("relationship", relation.getRelationship());
            memberInfo.put("isPrimary", relation.getIsPrimary());
            memberInfo.put("canManageHealth", relation.getCanManageHealth());
            memberInfo.put("canRequestService", relation.getCanRequestService());
            memberInfo.put("createdAt", relation.getCreatedAt());

            // 获取老人信息
            Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(relation.getElderId());
            if (elderOpt.isPresent()) {
                memberInfo.put("elderName", elderOpt.get().getTrueName());
                memberInfo.put("elderAge", calculateAge(elderOpt.get().getBirthDate()));
            }

            return memberInfo;
        }).collect(Collectors.toList());
    }

    /**
     * 将User转换为UserDTO
     */
    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }

    /**
     * 计算年龄
     */
    private int calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return 0;
        }

        LocalDate now = LocalDate.now();
        int age = now.getYear() - birthDate.getYear();

        // 如果当前月份小于出生月份，或者月份相同但日期小于出生日期，则年龄减1
        if (now.getMonthValue() < birthDate.getMonthValue() ||
                (now.getMonthValue() == birthDate.getMonthValue() &&
                        now.getDayOfMonth() < birthDate.getDayOfMonth())) {
            age--;
        }

        return age;
    }

    // 可选：添加其他有用的方法

    /**
     * 搜索普通用户（按真实姓名）
     */
    public CommonDTO searchNormalUsers(String trueName) {
        if (!StringUtils.hasText(trueName) || trueName.length() < 2) {
            return CommonDTO.error("搜索关键词至少需要2个字符");
        }

        List<NormalUser> normalUsers = normalUserMapper.findByTrueName(trueName);

        // 获取用户基础信息
        List<Map<String, Object>> result = normalUsers.stream()
                .map(normalUser -> {
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("normalUser", normalUser);

                    // 获取用户基础信息
                    Optional<User> userOpt = userMapper.findById(normalUser.getUserId());
                    userOpt.ifPresent(user -> userInfo.put("user", convertToUserDTO(user)));

                    // 计算年龄
                    if (normalUser.getBirthDate() != null) {
                        userInfo.put("age", calculateAge(normalUser.getBirthDate()));
                    }

                    return userInfo;
                })
                .collect(Collectors.toList());

        return CommonDTO.success(String.format("找到%d个用户", result.size()), result);
    }

    /**
     * 获取普通用户统计信息
     */
    public CommonDTO getNormalUserStatistics() {
        // 获取所有普通用户
        List<User> normalUsers = userMapper.findByUserType("normal");

        // 统计信息
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", normalUsers.size());

        // 按性别统计
        int maleCount = 0;
        int femaleCount = 0;
        int otherGender = 0;
        int unknownGender = 0;

        for (User user : normalUsers) {
            Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(user.getUserId());
            if (normalUserOpt.isPresent()) {
                String gender = normalUserOpt.get().getGender();
                if ("male".equalsIgnoreCase(gender)) {
                    maleCount++;
                } else if ("female".equalsIgnoreCase(gender)) {
                    femaleCount++;
                } else if ("other".equalsIgnoreCase(gender)) {
                    otherGender++;
                } else {
                    unknownGender++;
                }
            } else {
                unknownGender++;
            }
        }

        stats.put("maleCount", maleCount);
        stats.put("femaleCount", femaleCount);
        stats.put("otherGender", otherGender);
        stats.put("unknownGender", unknownGender);

        // 按年龄段统计
        Map<String, Integer> ageGroupStats = new HashMap<>();
        ageGroupStats.put("少年(0-17)", 0);
        ageGroupStats.put("青年(18-44)", 0);
        ageGroupStats.put("中年(45-59)", 0);
        ageGroupStats.put("老年(60+)", 0);

        for (User user : normalUsers) {
            Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(user.getUserId());
            if (normalUserOpt.isPresent() && normalUserOpt.get().getBirthDate() != null) {
                int age = calculateAge(normalUserOpt.get().getBirthDate());

                if (age <= 17) {
                    ageGroupStats.put("少年(0-17)", ageGroupStats.get("少年(0-17)") + 1);
                } else if (age <= 44) {
                    ageGroupStats.put("青年(18-44)", ageGroupStats.get("青年(18-44)") + 1);
                } else if (age <= 59) {
                    ageGroupStats.put("中年(45-59)", ageGroupStats.get("中年(45-59)") + 1);
                } else {
                    ageGroupStats.put("老年(60+)", ageGroupStats.get("老年(60+)") + 1);
                }
            }
        }

        stats.put("ageGroupStats", ageGroupStats);

        // 按活跃状态统计
        long activeCount = normalUsers.stream()
                .filter(User::getIsActive)
                .count();
        stats.put("activeCount", activeCount);
        stats.put("inactiveCount", normalUsers.size() - activeCount);

        return CommonDTO.success("获取普通用户统计信息成功", stats);
    }

    /**
     * 批量更新普通用户信息
     */
    @Transactional
    public CommonDTO batchUpdateNormalUsers(List<NormalUser> normalUsers) {
        if (normalUsers == null || normalUsers.isEmpty()) {
            return CommonDTO.error("用户列表不能为空");
        }

        int successCount = 0;
        int failedCount = 0;
        List<Map<String, Object>> results = new ArrayList<>();

        for (NormalUser normalUser : normalUsers) {
            if (normalUser.getUserId() == null || normalUser.getUserId() <= 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("userId", normalUser.getUserId());
                result.put("status", "failed");
                result.put("message", "用户ID无效");
                results.add(result);
                failedCount++;
                continue;
            }

            try {
                CommonDTO updateResult = updateNormalUser(normalUser.getUserId(), normalUser);

                Map<String, Object> result = new HashMap<>();
                result.put("userId", normalUser.getUserId());

                if (updateResult.getCode() == 200) {
                    result.put("status", "success");
                    result.put("message", "更新成功");
                    successCount++;
                } else {
                    result.put("status", "failed");
                    result.put("message", updateResult.getMessage());
                    failedCount++;
                }

                results.add(result);
            } catch (Exception e) {
                log.error("批量更新用户失败: userId={}", normalUser.getUserId(), e);

                Map<String, Object> result = new HashMap<>();
                result.put("userId", normalUser.getUserId());
                result.put("status", "failed");
                result.put("message", "更新异常: " + e.getMessage());
                results.add(result);
                failedCount++;
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", normalUsers.size());
        summary.put("successCount", successCount);
        summary.put("failedCount", failedCount);
        summary.put("results", results);

        return CommonDTO.success("批量更新完成", summary);
    }

    /**
     * 设置紧急联系人偏好
     */
    public CommonDTO setEmergencyCallPreference(Integer userId, String preference) {
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        if (!StringUtils.hasText(preference) ||
                (!"emergency1".equals(preference) && !"emergency2".equals(preference) && !"emergency3".equals(preference))) {
            return CommonDTO.error("紧急联系人偏好必须为 emergency1、emergency2 或 emergency3");
        }

        Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(userId);
        if (!normalUserOpt.isPresent()) {
            return CommonDTO.error(404, "普通用户详细信息不存在");
        }

        NormalUser normalUser = normalUserOpt.get();
        normalUser.setCallPreference(preference);
        normalUser.setUpdatedAt(LocalDateTime.now());

        int result = normalUserMapper.update(normalUser);
        if (result > 0) {
            return CommonDTO.success("设置紧急联系人偏好成功", normalUser);
        } else {
            return CommonDTO.error("设置紧急联系人偏好失败");
        }
    }

    /**
     * 获取用户的紧急联系人
     */
    public CommonDTO getEmergencyContacts(Integer userId) {
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        Optional<NormalUser> normalUserOpt = normalUserMapper.findByUserId(userId);
        if (!normalUserOpt.isPresent()) {
            return CommonDTO.error(404, "普通用户详细信息不存在");
        }

        NormalUser normalUser = normalUserOpt.get();

        Map<String, Object> contacts = new HashMap<>();
        contacts.put("callPreference", normalUser.getCallPreference());

        if (StringUtils.hasText(normalUser.getEmergencyContact1())) {
            contacts.put("emergencyContact1", normalUser.getEmergencyContact1());
        }
        if (StringUtils.hasText(normalUser.getEmergencyContact2())) {
            contacts.put("emergencyContact2", normalUser.getEmergencyContact2());
        }
        if (StringUtils.hasText(normalUser.getEmergencyContact3())) {
            contacts.put("emergencyContact3", normalUser.getEmergencyContact3());
        }

        return CommonDTO.success("获取紧急联系人成功", contacts);
    }
}