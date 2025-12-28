package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.Service;
import org.example.elder_system.mapper.ServiceMapper;
import org.example.elder_system.service.ServiceManageService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceManageServiceImpl implements ServiceManageService {

    private final ServiceMapper serviceMapper;

    /**
     * 获取服务详情
     */
    @Override
    public CommonDTO getService(Integer serviceId) {
        try {
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            Optional<Service> serviceOpt = serviceMapper.findById(serviceId);
            if (!serviceOpt.isPresent()) {
                return CommonDTO.error(404, "服务不存在");
            }

            return CommonDTO.success(serviceOpt.get());
        } catch (Exception e) {
            log.error("获取服务详情失败，serviceId: {}", serviceId, e);
            return CommonDTO.error("获取服务详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有服务（分页）
     */
    @Override
    public PageDTO<Service> getAllServices(Integer pageNum, Integer pageSize) {
        try {
            // 验证分页参数
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            }

            // 获取所有服务
            List<Service> allServices = serviceMapper.findAll();

            // 按创建时间倒序排序
            allServices.sort(Comparator.comparing(Service::getCreatedAt).reversed());

            // 分页处理
            int total = allServices.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<Service> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = allServices.subList(startIndex, endIndex);
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取所有服务失败", e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 根据标签获取服务
     */
    @Override
    public List<Service> getServicesByTag(String serviceTag) {
        try {
            if (!StringUtils.hasText(serviceTag)) {
                return Collections.emptyList();
            }

            return serviceMapper.findByTag(serviceTag).stream()
                    .sorted(Comparator.comparing(Service::getCreatedAt).reversed())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据标签获取服务失败，serviceTag: {}", serviceTag, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取所有可用服务
     */
    @Override
    public List<Service> getAvailableServices() {
        try {
            return serviceMapper.findAllAvailable().stream()
                    .sorted(Comparator.comparing(Service::getCreatedAt).reversed())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取可用服务失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 根据服务名称获取服务
     */
    @Override
    public Service getServiceByName(String serviceName) {
        try {
            if (!StringUtils.hasText(serviceName)) {
                return null;
            }

            Optional<Service> serviceOpt = serviceMapper.findByName(serviceName);
            return serviceOpt.orElse(null);
        } catch (Exception e) {
            log.error("根据名称获取服务失败，serviceName: {}", serviceName, e);
            return null;
        }
    }

    /**
     * 创建服务
     */
    @Override
    @Transactional
    public CommonDTO createService(Service service) {
        try {
            if (service == null) {
                return CommonDTO.error("服务信息不能为空");
            }

            // 验证必要字段
            if (!StringUtils.hasText(service.getServiceName())) {
                return CommonDTO.error("服务名称不能为空");
            }
            if (!StringUtils.hasText(service.getServiceTag())) {
                return CommonDTO.error("服务标签不能为空");
            }
            if (service.getBasePrice() == null || service.getBasePrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return CommonDTO.error("基础价格必须大于0");
            }

            // 检查服务名称是否已存在
            Optional<Service> existingService = serviceMapper.findByName(service.getServiceName());
            if (existingService.isPresent()) {
                return CommonDTO.error("服务名称已存在");
            }

            // 设置默认值
            if (service.getIsAvailable() == null) {
                service.setIsAvailable(true);
            }

            LocalDateTime now = LocalDateTime.now();
            service.setCreatedAt(now);
            service.setUpdatedAt(now);

            // 插入服务
            int result = serviceMapper.insert(service);
            if (result <= 0) {
                return CommonDTO.error("创建服务失败");
            }

            return CommonDTO.success("服务创建成功", service);
        } catch (Exception e) {
            log.error("创建服务失败", e);
            throw new RuntimeException("创建服务失败：" + e.getMessage());
        }
    }

    /**
     * 更新服务
     */
    @Override
    @Transactional
    public CommonDTO updateService(Integer serviceId, Service service) {
        try {
            if (serviceId == null || service == null) {
                return CommonDTO.error("服务ID和服务信息不能为空");
            }

            // 检查服务是否存在
            Optional<Service> existingServiceOpt = serviceMapper.findById(serviceId);
            if (!existingServiceOpt.isPresent()) {
                return CommonDTO.error(404, "服务不存在");
            }

            Service existingService = existingServiceOpt.get();

            // 验证必要字段
            if (StringUtils.hasText(service.getServiceName())) {
                // 检查服务名称是否与其他服务冲突
                Optional<Service> nameConflictService = serviceMapper.findByName(service.getServiceName());
                if (nameConflictService.isPresent() &&
                        !nameConflictService.get().getServiceId().equals(serviceId)) {
                    return CommonDTO.error("服务名称已存在");
                }
            }

            if (service.getBasePrice() != null && service.getBasePrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return CommonDTO.error("基础价格必须大于0");
            }

            // 更新可修改字段
            updateServiceFields(existingService, service);

            // 设置更新时间
            existingService.setUpdatedAt(LocalDateTime.now());

            // 更新服务
            int result = serviceMapper.update(existingService);
            if (result <= 0) {
                return CommonDTO.error("更新服务失败");
            }

            return CommonDTO.success("服务更新成功", existingService);
        } catch (Exception e) {
            log.error("更新服务失败，serviceId: {}", serviceId, e);
            throw new RuntimeException("更新服务失败：" + e.getMessage());
        }
    }

    /**
     * 停用服务
     */
    @Override
    @Transactional
    public CommonDTO deactivateService(Integer serviceId) {
        try {
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            // 检查服务是否存在
            Optional<Service> serviceOpt = serviceMapper.findById(serviceId);
            if (!serviceOpt.isPresent()) {
                return CommonDTO.error(404, "服务不存在");
            }

            // 检查服务是否已停用
            Service service = serviceOpt.get();
            if (Boolean.FALSE.equals(service.getIsAvailable())) {
                return CommonDTO.error("服务已处于停用状态");
            }

            // 停用服务
            int result = serviceMapper.deactivate(serviceId);
            if (result <= 0) {
                return CommonDTO.error("停用服务失败");
            }

            // 更新对象状态
            service.setIsAvailable(false);
            service.setUpdatedAt(LocalDateTime.now());

            return CommonDTO.success("服务已停用");
        } catch (Exception e) {
            log.error("停用服务失败，serviceId: {}", serviceId, e);
            throw new RuntimeException("停用服务失败：" + e.getMessage());
        }
    }

    /**
     * 激活服务
     */
    @Override
    @Transactional
    public CommonDTO activateService(Integer serviceId) {
        try {
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            // 检查服务是否存在
            Optional<Service> serviceOpt = serviceMapper.findById(serviceId);
            if (!serviceOpt.isPresent()) {
                return CommonDTO.error(404, "服务不存在");
            }

            // 检查服务是否已激活
            Service service = serviceOpt.get();
            if (Boolean.TRUE.equals(service.getIsAvailable())) {
                return CommonDTO.error("服务已处于激活状态");
            }

            // 激活服务
            int result = serviceMapper.activate(serviceId);
            if (result <= 0) {
                return CommonDTO.error("激活服务失败");
            }

            // 更新对象状态
            service.setIsAvailable(true);
            service.setUpdatedAt(LocalDateTime.now());

            return CommonDTO.success("服务已激活");
        } catch (Exception e) {
            log.error("激活服务失败，serviceId: {}", serviceId, e);
            throw new RuntimeException("激活服务失败：" + e.getMessage());
        }
    }

    /**
     * 删除服务
     */
    @Override
    @Transactional
    public CommonDTO deleteService(Integer serviceId) {
        try {
            if (serviceId == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            // 检查服务是否存在
            Optional<Service> serviceOpt = serviceMapper.findById(serviceId);
            if (!serviceOpt.isPresent()) {
                return CommonDTO.error(404, "服务不存在");
            }

            // 检查服务是否被使用
            if (isServiceInUse(serviceId)) {
                return CommonDTO.error("服务正在被使用，无法删除");
            }

            // 删除服务
            int result = serviceMapper.delete(serviceId);
            if (result <= 0) {
                return CommonDTO.error("删除服务失败");
            }

            return CommonDTO.success("服务删除成功");
        } catch (Exception e) {
            log.error("删除服务失败，serviceId: {}", serviceId, e);
            throw new RuntimeException("删除服务失败：" + e.getMessage());
        }
    }

    /**
     * 更新服务字段
     */
    private void updateServiceFields(Service existing, Service updates) {
        if (StringUtils.hasText(updates.getServiceName())) {
            existing.setServiceName(updates.getServiceName());
        }
        if (StringUtils.hasText(updates.getServiceTag())) {
            existing.setServiceTag(updates.getServiceTag());
        }
        if (StringUtils.hasText(updates.getDescription())) {
            existing.setDescription(updates.getDescription());
        }
        if (updates.getBasePrice() != null) {
            existing.setBasePrice(updates.getBasePrice());
        }
        if (updates.getMinDuration() != null) {
            existing.setMinDuration(updates.getMinDuration());
        }
        if (updates.getMaxDuration() != null) {
            existing.setMaxDuration(updates.getMaxDuration());
        }
        if (StringUtils.hasText(updates.getRequirements())) {
            existing.setRequirements(updates.getRequirements());
        }
        if (StringUtils.hasText(updates.getServiceProcedure())) {
            existing.setServiceProcedure(updates.getServiceProcedure());
        }
        if (StringUtils.hasText(updates.getPrecautions())) {
            existing.setPrecautions(updates.getPrecautions());
        }
        if (updates.getIsAvailable() != null) {
            existing.setIsAvailable(updates.getIsAvailable());
        }
    }

    /**
     * 检查服务是否正在被使用
     */
    private boolean isServiceInUse(Integer serviceId) {
        // 在实际项目中，这里应该检查是否有订单或服务请求关联到此服务
        // 这里返回false模拟检查通过
        return false;
    }
}