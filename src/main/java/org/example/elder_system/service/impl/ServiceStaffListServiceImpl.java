package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.ServiceStaffList;
import org.example.elder_system.mapper.ServiceStaffListMapper;
import org.example.elder_system.service.ServiceStaffListService;
import org.example.elder_system.service.dto.CommonDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceStaffListServiceImpl implements ServiceStaffListService {

    private final ServiceStaffListMapper serviceStaffListMapper;

    /**
     * 添加服务-员工关联
     */
    @Override
    @Transactional
    public CommonDTO addServiceStaff(ServiceStaffList serviceStaffList) {
        try {
            // 参数验证
            if (serviceStaffList == null) {
                return CommonDTO.error("服务员工关联信息不能为空");
            }

            if (serviceStaffList.getServiceId() == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            if (serviceStaffList.getStaffId() == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 检查是否已存在相同的关联
            ServiceStaffList existing = serviceStaffListMapper.findByServiceAndStaff(
                    serviceStaffList.getServiceId(), serviceStaffList.getStaffId());
            if (existing != null) {
                return CommonDTO.error("该服务与员工的关联已存在");
            }

            // 验证技能等级
            if (!StringUtils.hasText(serviceStaffList.getProficiencyLevel())) {
                return CommonDTO.error("技能等级不能为空");
            }

            if (!isValidProficiencyLevel(serviceStaffList.getProficiencyLevel())) {
                return CommonDTO.error("技能等级无效，应为：beginner, intermediate, advanced, expert");
            }

            // 验证可用性状态
            if (!StringUtils.hasText(serviceStaffList.getAvailabilityStatus())) {
                serviceStaffList.setAvailabilityStatus("available");
            } else if (!isValidAvailabilityStatus(serviceStaffList.getAvailabilityStatus())) {
                return CommonDTO.error("可用性状态无效，应为：available, limited, unavailable");
            }

            // 设置默认值
            if (serviceStaffList.getIsPrimary() == null) {
                serviceStaffList.setIsPrimary(false);
            }

            if (serviceStaffList.getCertificationDate() == null) {
                serviceStaffList.setCertificationDate(LocalDate.now());
            }

            if (serviceStaffList.getYearsExperience() == null) {
                serviceStaffList.setYearsExperience(0);
            }

            // 设置时间戳
            LocalDateTime now = LocalDateTime.now();
            serviceStaffList.setCreatedAt(now);
            serviceStaffList.setUpdatedAt(now);

            // 插入数据
            int result = serviceStaffListMapper.insert(serviceStaffList);
            if (result <= 0) {
                return CommonDTO.error("添加服务员工关联失败");
            }

            log.info("添加服务-员工关联成功，serviceId: {}, staffId: {}, proficiencyLevel: {}",
                    serviceStaffList.getServiceId(), serviceStaffList.getStaffId(),
                    serviceStaffList.getProficiencyLevel());

            return CommonDTO.success("添加成功", serviceStaffList);
        } catch (Exception e) {
            log.error("添加服务员工关联失败", e);
            throw new RuntimeException("添加服务员工关联失败: " + e.getMessage());
        }
    }

    /**
     * 更新服务-员工关联
     */
    @Override
    @Transactional
    public CommonDTO updateServiceStaff(ServiceStaffList serviceStaffList) {
        try {
            // 参数验证
            if (serviceStaffList == null) {
                return CommonDTO.error("服务员工关联信息不能为空");
            }

            if (serviceStaffList.getServiceId() == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            if (serviceStaffList.getStaffId() == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 检查关联是否存在
            ServiceStaffList existing = serviceStaffListMapper.findByServiceAndStaff(
                    serviceStaffList.getServiceId(), serviceStaffList.getStaffId());
            if (existing == null) {
                return CommonDTO.error(404, "服务员工关联不存在");
            }

            // 验证技能等级
            if (StringUtils.hasText(serviceStaffList.getProficiencyLevel())) {
                if (!isValidProficiencyLevel(serviceStaffList.getProficiencyLevel())) {
                    return CommonDTO.error("技能等级无效，应为：beginner, intermediate, advanced, expert");
                }
                existing.setProficiencyLevel(serviceStaffList.getProficiencyLevel());
            }

            // 验证可用性状态
            if (StringUtils.hasText(serviceStaffList.getAvailabilityStatus())) {
                if (!isValidAvailabilityStatus(serviceStaffList.getAvailabilityStatus())) {
                    return CommonDTO.error("可用性状态无效，应为：available, limited, unavailable");
                }
                existing.setAvailabilityStatus(serviceStaffList.getAvailabilityStatus());
            }

            // 更新其他字段
            if (serviceStaffList.getCertificationDate() != null) {
                existing.setCertificationDate(serviceStaffList.getCertificationDate());
            }

            if (serviceStaffList.getYearsExperience() != null) {
                existing.setYearsExperience(serviceStaffList.getYearsExperience());
            }

            if (serviceStaffList.getIsPrimary() != null) {
                // 如果设置为主要，需要将其他关联的isPrimary设为false
                if (serviceStaffList.getIsPrimary()) {
                    clearPrimaryStatus(existing.getServiceId(), existing.getStaffId());
                }
                existing.setIsPrimary(serviceStaffList.getIsPrimary());
            }

            // 更新更新时间
            existing.setUpdatedAt(LocalDateTime.now());

            // 执行更新
            int result = serviceStaffListMapper.update(existing);
            if (result <= 0) {
                return CommonDTO.error("更新服务员工关联失败");
            }

            log.info("更新服务-员工关联成功，serviceId: {}, staffId: {}",
                    serviceStaffList.getServiceId(), serviceStaffList.getStaffId());

            return CommonDTO.success("更新成功", existing);
        } catch (Exception e) {
            log.error("更新服务员工关联失败", e);
            throw new RuntimeException("更新服务员工关联失败: " + e.getMessage());
        }
    }

    /**
     * 删除服务-员工关联
     */
    @Override
    @Transactional
    public CommonDTO deleteServiceStaff(Integer serviceId, Integer staffId) {
        try {
            // 参数验证
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 检查关联是否存在
            ServiceStaffList existing = serviceStaffListMapper.findByServiceAndStaff(serviceId, staffId);
            if (existing == null) {
                return CommonDTO.error(404, "服务员工关联不存在");
            }

            // 执行删除
            int result = serviceStaffListMapper.delete(serviceId, staffId);
            if (result <= 0) {
                return CommonDTO.error("删除服务员工关联失败");
            }

            log.info("删除服务-员工关联成功，serviceId: {}, staffId: {}", serviceId, staffId);

            return CommonDTO.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除服务员工关联失败，serviceId: {}, staffId: {}", serviceId, staffId, e);
            throw new RuntimeException("删除服务员工关联失败: " + e.getMessage());
        }
    }

    /**
     * 获取服务-员工关联详情
     */
    @Override
    public ServiceStaffList getServiceStaff(Integer serviceId, Integer staffId) {
        try {
            if (serviceId == null || staffId == null) {
                log.warn("获取服务员工关联详情参数为空，serviceId: {}, staffId: {}", serviceId, staffId);
                return null;
            }

            return serviceStaffListMapper.findByServiceAndStaff(serviceId, staffId);
        } catch (Exception e) {
            log.error("获取服务员工关联详情失败，serviceId: {}, staffId: {}", serviceId, staffId, e);
            return null;
        }
    }

    /**
     * 根据服务ID获取关联的员工列表
     */
    @Override
    public List<ServiceStaffList> getStaffByServiceId(Integer serviceId) {
        try {
            if (serviceId == null) {
                log.warn("获取服务关联员工列表参数为空，serviceId: {}", serviceId);
                return List.of();
            }

            return serviceStaffListMapper.findByServiceId(serviceId);
        } catch (Exception e) {
            log.error("获取服务关联员工列表失败，serviceId: {}", serviceId, e);
            return List.of();
        }
    }

    /**
     * 根据员工ID获取关联的服务列表
     */
    @Override
    public List<ServiceStaffList> getServicesByStaffId(Integer staffId) {
        try {
            if (staffId == null) {
                log.warn("获取员工关联服务列表参数为空，staffId: {}", staffId);
                return List.of();
            }

            return serviceStaffListMapper.findByStaffId(staffId);
        } catch (Exception e) {
            log.error("获取员工关联服务列表失败，staffId: {}", staffId, e);
            return List.of();
        }
    }

    /**
     * 根据服务ID获取可用的员工列表
     */
    @Override
    public List<ServiceStaffList> getAvailableStaffByServiceId(Integer serviceId) {
        try {
            if (serviceId == null) {
                log.warn("获取可用员工列表参数为空，serviceId: {}", serviceId);
                return List.of();
            }

            return serviceStaffListMapper.findAvailableByServiceId(serviceId);
        } catch (Exception e) {
            log.error("获取可用员工列表失败，serviceId: {}", serviceId, e);
            return List.of();
        }
    }

    /**
     * 更新可用性状态
     */
    @Override
    @Transactional
    public CommonDTO updateAvailabilityStatus(Integer serviceId, Integer staffId, String availabilityStatus) {
        try {
            // 参数验证
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            if (!StringUtils.hasText(availabilityStatus)) {
                return CommonDTO.error("可用性状态不能为空");
            }

            if (!isValidAvailabilityStatus(availabilityStatus)) {
                return CommonDTO.error("可用性状态无效，应为：available, limited, unavailable");
            }

            // 检查关联是否存在
            ServiceStaffList existing = serviceStaffListMapper.findByServiceAndStaff(serviceId, staffId);
            if (existing == null) {
                return CommonDTO.error(404, "服务员工关联不存在");
            }

            // 执行更新
            int result = serviceStaffListMapper.updateAvailabilityStatus(serviceId, staffId, availabilityStatus);
            if (result <= 0) {
                return CommonDTO.error("更新可用性状态失败");
            }

            log.info("更新可用性状态成功，serviceId: {}, staffId: {}, availabilityStatus: {}",
                    serviceId, staffId, availabilityStatus);

            return CommonDTO.success("更新成功", null);
        } catch (Exception e) {
            log.error("更新可用性状态失败，serviceId: {}, staffId: {}", serviceId, staffId, e);
            throw new RuntimeException("更新可用性状态失败: " + e.getMessage());
        }
    }

    /**
     * 根据服务ID删除所有关联
     */
    @Override
    @Transactional
    public CommonDTO deleteByServiceId(Integer serviceId) {
        try {
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            // 检查是否有关联存在
            List<ServiceStaffList> staffList = serviceStaffListMapper.findByServiceId(serviceId);
            if (staffList.isEmpty()) {
                return CommonDTO.success("没有需要删除的关联", null);
            }

            // 执行删除
            int deletedCount = serviceStaffListMapper.deleteByServiceId(serviceId);

            log.info("根据服务ID删除关联成功，serviceId: {}, 删除数量: {}", serviceId, deletedCount);

            return CommonDTO.success("删除成功，共删除 " + deletedCount + " 条关联记录", null);
        } catch (Exception e) {
            log.error("根据服务ID删除关联失败，serviceId: {}", serviceId, e);
            throw new RuntimeException("根据服务ID删除关联失败: " + e.getMessage());
        }
    }

    /**
     * 根据员工ID删除所有关联
     */
    @Override
    @Transactional
    public CommonDTO deleteByStaffId(Integer staffId) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 检查是否有关联存在
            List<ServiceStaffList> serviceList = serviceStaffListMapper.findByStaffId(staffId);
            if (serviceList.isEmpty()) {
                return CommonDTO.success("没有需要删除的关联", null);
            }

            // 执行删除
            int deletedCount = serviceStaffListMapper.deleteByStaffId(staffId);

            log.info("根据员工ID删除关联成功，staffId: {}, 删除数量: {}", staffId, deletedCount);

            return CommonDTO.success("删除成功，共删除 " + deletedCount + " 条关联记录", null);
        } catch (Exception e) {
            log.error("根据员工ID删除关联失败，staffId: {}", staffId, e);
            throw new RuntimeException("根据员工ID删除关联失败: " + e.getMessage());
        }
    }

    /**
     * 验证技能等级是否有效
     */
    private boolean isValidProficiencyLevel(String proficiencyLevel) {
        if (!StringUtils.hasText(proficiencyLevel)) {
            return false;
        }

        return proficiencyLevel.equals("beginner") ||
                proficiencyLevel.equals("intermediate") ||
                proficiencyLevel.equals("advanced") ||
                proficiencyLevel.equals("expert");
    }

    /**
     * 验证可用性状态是否有效
     */
    private boolean isValidAvailabilityStatus(String availabilityStatus) {
        if (!StringUtils.hasText(availabilityStatus)) {
            return false;
        }

        return availabilityStatus.equals("available") ||
                availabilityStatus.equals("limited") ||
                availabilityStatus.equals("unavailable");
    }

    /**
     * 清除指定服务下的主要状态
     */
    private void clearPrimaryStatus(Integer serviceId, Integer excludeStaffId) {
        try {
            List<ServiceStaffList> staffList = serviceStaffListMapper.findByServiceId(serviceId);
            for (ServiceStaffList staff : staffList) {
                if (staff.getIsPrimary() != null && staff.getIsPrimary() &&
                        !staff.getStaffId().equals(excludeStaffId)) {
                    staff.setIsPrimary(false);
                    serviceStaffListMapper.update(staff);
                }
            }
        } catch (Exception e) {
            log.error("清除主要状态失败，serviceId: {}", serviceId, e);
        }
    }
}