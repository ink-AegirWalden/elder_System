package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.Staff;
import org.example.elder_system.entity.User;
import org.example.elder_system.mapper.StaffMapper;
import org.example.elder_system.mapper.UserMapper;
import org.example.elder_system.service.StaffService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.StaffDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    private final StaffMapper staffMapper;
    private final UserMapper userMapper;

    /**
     * 获取员工详情信息
     */
    @Override
    public CommonDTO getStaffInfo(Integer staffId) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 获取员工信息
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return CommonDTO.error(404, "员工不存在");
            }

            Staff staff = staffOpt.get();
            StaffDTO staffDTO = convertToDTO(staff);

            // 获取关联的用户信息
            if (staff.getUserId() != null) {
                Optional<User> userOpt = userMapper.findById(staff.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    // 合并用户信息到DTO
                    staffDTO.setPhone(user.getPhone());
                    staffDTO.setEmail(user.getEmail());
                }
            }

            return CommonDTO.success(staffDTO);
        } catch (Exception e) {
            log.error("获取员工信息失败，staffId: {}", staffId, e);
            return CommonDTO.error("获取员工信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有员工（分页）
     */
    @Override
    public PageDTO<StaffDTO> getAllStaff(Integer pageNum, Integer pageSize) {
        try {
            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            // 获取所有员工
            List<Staff> allStaff = staffMapper.findAll();

            // 按创建时间倒序排序
            allStaff.sort(Comparator.comparing(Staff::getCreatedAt).reversed());

            // 分页处理
            int total = allStaff.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<StaffDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = allStaff.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取所有员工列表失败", e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 根据状态获取员工列表
     */
    @Override
    public List<StaffDTO> getStaffByStatus(String status) {
        try {
            if (!StringUtils.hasText(status)) {
                return Collections.emptyList();
            }

            List<Staff> staffList = staffMapper.findByStatus(status);

            return staffList.stream()
                    .sorted(Comparator.comparing(Staff::getCreatedAt).reversed())
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据状态获取员工列表失败，status: {}", status, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取可用员工（空闲或值班状态）
     */
    @Override
    public List<StaffDTO> getAvailableStaff() {
        try {
            List<Staff> availableStaff = new ArrayList<>();

            // 获取空闲状态的员工
            List<Staff> freeStaff = staffMapper.findByStatus("free");
            availableStaff.addAll(freeStaff);

            // 获取值班状态的员工
            List<Staff> onDutyStaff = staffMapper.findByStatus("off_duty");
            availableStaff.addAll(onDutyStaff);

            // 去重（基于员工ID）
            Map<Integer, Staff> staffMap = new HashMap<>();
            for (Staff staff : availableStaff) {
                staffMap.put(staff.getStaffId(), staff);
            }

            // 按评分排序
            return staffMap.values().stream()
                    .sorted(Comparator.comparing(Staff::getRating).reversed()
                            .thenComparing(Staff::getExperienceYears).reversed())
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取可用员工列表失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取认证员工列表
     */
    @Override
    public List<StaffDTO> getCertifiedStaff() {
        try {
            List<Staff> certifiedStaff = staffMapper.findCertifiedStaff();

            return certifiedStaff.stream()
                    .sorted(Comparator.comparing(Staff::getRating).reversed()
                            .thenComparing(Staff::getExperienceYears).reversed())
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取认证员工列表失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 更新员工状态
     */
    @Override
    @Transactional
    public CommonDTO updateStaffStatus(Integer staffId, String status) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            if (!StringUtils.hasText(status)) {
                return CommonDTO.error("状态不能为空");
            }

            // 验证状态有效性
            if (!isValidStaffStatus(status)) {
                return CommonDTO.error("状态无效，应为：free, busy, off_duty, on_leave");
            }

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return CommonDTO.error(404, "员工不存在");
            }

            Staff staff = staffOpt.get();

            // 检查状态是否已相同
            if (status.equals(staff.getStatus())) {
                return CommonDTO.error("员工已处于该状态");
            }

            // 更新状态
            int result = staffMapper.updateStatus(staffId, status);
            if (result <= 0) {
                return CommonDTO.error("更新员工状态失败");
            }

            // 更新实体信息
            staff.setStatus(status);
            staff.setUpdatedAt(LocalDateTime.now());

            log.info("更新员工状态成功，staffId: {}, 状态: {} -> {}", staffId, staff.getStatus(), status);

            Map<String, Object> data = new HashMap<>();
            data.put("staffId", staffId);
            data.put("oldStatus", staff.getStatus());
            data.put("newStatus", status);
            data.put("updatedAt", staff.getUpdatedAt());

            return CommonDTO.success("员工状态更新成功", data);
        } catch (Exception e) {
            log.error("更新员工状态失败，staffId: {}, status: {}", staffId, status, e);
            throw new RuntimeException("更新员工状态失败：" + e.getMessage());
        }
    }

    /**
     * 更新员工评分
     */
    @Override
    @Transactional
    public CommonDTO updateStaffRating(Integer staffId, Integer rating) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            if (rating == null || rating < 1 || rating > 5) {
                return CommonDTO.error("评分必须为1-5的整数");
            }

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return CommonDTO.error(404, "员工不存在");
            }

            Staff staff = staffOpt.get();

            // 获取当前评分和评价次数
            BigDecimal currentRating = staff.getRating() != null ? staff.getRating() : BigDecimal.ZERO;
            Integer currentRatingCount = staff.getRatingCount() != null ? staff.getRatingCount() : 0;

            // 计算新评分
            BigDecimal ratingValue = new BigDecimal(rating);
            BigDecimal totalScore = currentRating.multiply(new BigDecimal(currentRatingCount)).add(ratingValue);
            Integer newRatingCount = currentRatingCount + 1;
            BigDecimal newRating = totalScore.divide(new BigDecimal(newRatingCount), 2, RoundingMode.HALF_UP);

            // 更新评分
            int result = staffMapper.updateRating(staffId, newRating, newRatingCount);
            if (result <= 0) {
                return CommonDTO.error("更新员工评分失败");
            }

            // 更新实体信息
            staff.setRating(newRating);
            staff.setRatingCount(newRatingCount);
            staff.setUpdatedAt(LocalDateTime.now());

            log.info("更新员工评分成功，staffId: {}, 新评分: {}, 评价次数: {}",
                    staffId, newRating, newRatingCount);

            Map<String, Object> data = new HashMap<>();
            data.put("staffId", staffId);
            data.put("newRating", newRating);
            data.put("ratingCount", newRatingCount);
            data.put("previousRating", currentRating);
            data.put("previousRatingCount", currentRatingCount);
            data.put("updatedAt", staff.getUpdatedAt());

            return CommonDTO.success("员工评分更新成功", data);
        } catch (Exception e) {
            log.error("更新员工评分失败，staffId: {}, rating: {}", staffId, rating, e);
            throw new RuntimeException("更新员工评分失败：" + e.getMessage());
        }
    }

    /**
     * 获取员工统计信息
     */
    @Override
    public CommonDTO getStaffStatistics(Integer staffId) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return CommonDTO.error(404, "员工不存在");
            }

            Staff staff = staffOpt.get();

            // 构建统计信息
            Map<String, Object> statistics = new HashMap<>();

            // 基本信息
            statistics.put("staffId", staff.getStaffId());
            statistics.put("fullName", staff.getFullName());
            statistics.put("status", staff.getStatus());

            // 技能和认证信息
            statistics.put("rating", staff.getRating());
            statistics.put("ratingCount", staff.getRatingCount());
            statistics.put("isCertified", staff.getIsCertified());
            statistics.put("certificationDate", staff.getCertificationDate());
            statistics.put("experienceYears", staff.getExperienceYears());

            // 薪资信息
            statistics.put("hourlyRate", staff.getHourlyRate());

            // 专业信息
            statistics.put("specialties", staff.getSpecialties());

            // 工作时间统计（这里需要根据实际情况获取）
            statistics.put("totalWorkingHours", 0); // 待实现
            statistics.put("completedServices", 0); // 待实现
            statistics.put("customerSatisfaction", staff.getRating()); // 使用评分作为满意度

            // 获取用户关联信息
            if (staff.getUserId() != null) {
                Optional<User> userOpt = userMapper.findById(staff.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("username", user.getUsername());
                    userInfo.put("phone", user.getPhone());
                    userInfo.put("email", user.getEmail());
                    userInfo.put("userType", user.getUserType());
                    statistics.put("userInfo", userInfo);
                }
            }

            // 性能评估（模拟数据）
            if (staff.getRating() != null) {
                BigDecimal rating = staff.getRating();
                String performanceLevel;
                if (rating.compareTo(new BigDecimal("4.5")) >= 0) {
                    performanceLevel = "优秀";
                } else if (rating.compareTo(new BigDecimal("4.0")) >= 0) {
                    performanceLevel = "良好";
                } else if (rating.compareTo(new BigDecimal("3.0")) >= 0) {
                    performanceLevel = "合格";
                } else {
                    performanceLevel = "需改进";
                }
                statistics.put("performanceLevel", performanceLevel);
            }

            statistics.put("updatedAt", staff.getUpdatedAt());

            return CommonDTO.success("统计信息获取成功", statistics);
        } catch (Exception e) {
            log.error("获取员工统计信息失败，staffId: {}", staffId, e);
            return CommonDTO.error("获取统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 搜索员工（支持姓名、身份证号、状态等）
     */
    @Override
    public PageDTO<StaffDTO> searchStaff(String keyword, Integer pageNum, Integer pageSize) {
        try {
            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            // 获取所有员工
            List<Staff> allStaff = staffMapper.findAll();

            // 过滤条件
            List<Staff> filteredStaff = allStaff.stream()
                    .filter(staff -> {
                        // 如果关键字为空，返回所有
                        if (!StringUtils.hasText(keyword)) {
                            return true;
                        }

                        String searchKey = keyword.toLowerCase();

                        // 搜索姓名
                        boolean matchName = staff.getFullName() != null &&
                                staff.getFullName().toLowerCase().contains(searchKey);

                        // 搜索身份证号
                        boolean matchIdCard = staff.getIdCard() != null &&
                                staff.getIdCard().toLowerCase().contains(searchKey);

                        // 搜索状态
                        boolean matchStatus = staff.getStatus() != null &&
                                staff.getStatus().toLowerCase().contains(searchKey);

                        // 搜索ID
                        boolean matchId = staff.getStaffId().toString().contains(searchKey);

                        return matchName || matchIdCard || matchStatus || matchId;
                    })
                    .sorted(Comparator.comparing(Staff::getCreatedAt).reversed())
                    .collect(Collectors.toList());

            // 分页处理
            int total = filteredStaff.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<StaffDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = filteredStaff.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("搜索员工失败，keyword: {}", keyword, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 转换Staff为StaffDTO
     */
    private StaffDTO convertToDTO(Staff staff) {
        if (staff == null) {
            return null;
        }

        StaffDTO dto = new StaffDTO();
        BeanUtils.copyProperties(staff, dto);

        // 设置额外字段（这里根据需要设置）
        if (staff.getRating() != null) {
            dto.setRating(staff.getRating());
        }

        if (staff.getIsCertified() != null) {
            dto.setCertification(staff.getIsCertified() ? "已认证" : "未认证");
        }

        // 计算服务完成率（这里需要根据实际情况获取数据）
        dto.setTotalOrders(0); // 待实现
        dto.setCompletedOrders(0); // 待实现

        return dto;
    }

    /**
     * 验证员工状态是否有效
     */
    private boolean isValidStaffStatus(String status) {
        return status.equals("free") ||
                status.equals("busy") ||
                status.equals("off_duty") ||
                status.equals("on_leave");
    }
}