package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.*;
import org.example.elder_system.mapper.*;
import org.example.elder_system.service.ServiceRequestService;
import org.example.elder_system.service.dto.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private final ServiceRequestMapper serviceRequestMapper;
    private final ServiceMapper serviceMapper;
    private final NormalUserMapper normalUserMapper;
    private final StaffMapper staffMapper;
    private final OrderMapper orderMapper;

    /**
     * 创建服务请求
     */
    @Override
    @Transactional
    public CommonDTO createServiceRequest(ServiceRequestDTO requestDTO) {
        try {
            // 验证输入参数
            if (requestDTO == null) {
                return CommonDTO.error("请求信息不能为空");
            }

            if (requestDTO.getElderId() == null) {
                return CommonDTO.error("老人ID不能为空");
            }

            if (requestDTO.getServiceId() == null) {
                return CommonDTO.error("服务ID不能为空");
            }

            if (requestDTO.getSubmitId() == null) {
                return CommonDTO.error("提交人ID不能为空");
            }

            // 验证老人是否存在
            Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(requestDTO.getElderId());
            if (!elderOpt.isPresent()) {
                return CommonDTO.error(404, "老人不存在");
            }

            // 验证服务是否存在且可用
            Optional<org.example.elder_system.entity.Service> serviceOpt = serviceMapper.findById(requestDTO.getServiceId());
            if (!serviceOpt.isPresent()) {
                return CommonDTO.error(404, "服务不存在");
            }

            org.example.elder_system.entity.Service service = serviceOpt.get();
            if (!Boolean.TRUE.equals(service.getIsAvailable())) {
                return CommonDTO.error("服务不可用");
            }

            // 转换DTO为Entity
            ServiceRequest serviceRequest = new ServiceRequest();
            BeanUtils.copyProperties(requestDTO, serviceRequest, "requestId", "createTime", "updateTime", "finishTime", "updatedAt");

            // 设置默认值
            serviceRequest.setStatus("pending");
            serviceRequest.setPriority("medium");

            LocalDateTime now = LocalDateTime.now();
            serviceRequest.setCreateTime(now);
            serviceRequest.setUpdatedAt(now);

            // 插入服务请求
            int result = serviceRequestMapper.insert(serviceRequest);
            if (result <= 0) {
                return CommonDTO.error("创建服务请求失败");
            }

            // 返回创建的服务请求
            ServiceRequestDTO responseDTO = convertToDTO(serviceRequest);
            responseDTO.setServiceName(service.getServiceName());
            responseDTO.setServiceTag(service.getServiceTag());

            return CommonDTO.success("服务请求创建成功", responseDTO);
        } catch (Exception e) {
            log.error("创建服务请求失败", e);
            throw new RuntimeException("创建服务请求失败：" + e.getMessage());
        }
    }

    /**
     * 更新服务请求
     */
    @Override
    @Transactional
    public CommonDTO updateServiceRequest(Integer requestId, ServiceRequestDTO updateDTO) {
        try {
            if (requestId == null || updateDTO == null) {
                return CommonDTO.error("请求ID和更新信息不能为空");
            }

            // 检查服务请求是否存在
            Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
            if (!requestOpt.isPresent()) {
                return CommonDTO.error(404, "服务请求不存在");
            }

            ServiceRequest existingRequest = requestOpt.get();

            // 检查状态是否允许更新
            if (!canUpdateRequest(existingRequest)) {
                return CommonDTO.error("当前状态不允许更新服务请求");
            }

            // 验证服务ID是否更新
            if (updateDTO.getServiceId() != null && !updateDTO.getServiceId().equals(existingRequest.getServiceId())) {
                Optional<org.example.elder_system.entity.Service> serviceOpt = serviceMapper.findById(updateDTO.getServiceId());
                if (!serviceOpt.isPresent()) {
                    return CommonDTO.error(404, "服务不存在");
                }
                if (!Boolean.TRUE.equals(serviceOpt.get().getIsAvailable())) {
                    return CommonDTO.error("服务不可用");
                }
            }

            // 更新允许修改的字段
            updateRequestFields(existingRequest, updateDTO);

            existingRequest.setUpdatedAt(LocalDateTime.now());

            // 更新服务请求
            int result = serviceRequestMapper.update(existingRequest);
            if (result <= 0) {
                return CommonDTO.error("更新服务请求失败");
            }

            ServiceRequestDTO responseDTO = convertToDTO(existingRequest);
            return CommonDTO.success("服务请求更新成功", responseDTO);
        } catch (Exception e) {
            log.error("更新服务请求失败，requestId: {}", requestId, e);
            throw new RuntimeException("更新服务请求失败：" + e.getMessage());
        }
    }

    /**
     * 取消服务请求
     */
    @Override
    @Transactional
    public CommonDTO cancelServiceRequest(Integer requestId, String reason) {
        try {
            if (requestId == null) {
                return CommonDTO.error("请求ID不能为空");
            }

            // 检查服务请求是否存在
            Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
            if (!requestOpt.isPresent()) {
                return CommonDTO.error(404, "服务请求不存在");
            }

            ServiceRequest request = requestOpt.get();

            // 检查是否可以取消
            if (!canCancelRequest(request)) {
                return CommonDTO.error("当前状态不允许取消服务请求");
            }

            // 取消服务请求
            int result = serviceRequestMapper.cancelRequest(requestId, reason);
            if (result <= 0) {
                return CommonDTO.error("取消服务请求失败");
            }

            // 更新实体信息
            request.setStatus("cancelled");
            request.setCancelReason(reason);
            request.setUpdatedAt(LocalDateTime.now());

            return CommonDTO.success("服务请求已取消");
        } catch (Exception e) {
            log.error("取消服务请求失败，requestId: {}", requestId, e);
            throw new RuntimeException("取消服务请求失败：" + e.getMessage());
        }
    }

    /**
     * 获取服务请求详情
     */
    @Override
    public CommonDTO getServiceRequest(Integer requestId) {
        try {
            if (requestId == null) {
                return CommonDTO.error("请求ID不能为空");
            }

            Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
            if (!requestOpt.isPresent()) {
                return CommonDTO.error(404, "服务请求不存在");
            }

            ServiceRequest request = requestOpt.get();
            ServiceRequestDTO responseDTO = convertToDTO(request);

            // 获取关联的服务信息
            Optional<org.example.elder_system.entity.Service> serviceOpt = serviceMapper.findById(request.getServiceId());
            if (serviceOpt.isPresent()) {
                responseDTO.setServiceName(serviceOpt.get().getServiceName());
                responseDTO.setServiceTag(serviceOpt.get().getServiceTag());
            }

            return CommonDTO.success(responseDTO);
        } catch (Exception e) {
            log.error("获取服务请求详情失败，requestId: {}", requestId, e);
            return CommonDTO.error("获取服务请求详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户的服务请求列表（分页）
     */
    @Override
    public PageDTO<ServiceRequestDTO> getUserRequests(Integer submitId, Integer pageNum, Integer pageSize) {
        try {
            if (submitId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            List<ServiceRequest> requests = serviceRequestMapper.findBySubmitId(submitId);

            // 按创建时间倒序排序
            requests.sort(Comparator.comparing(ServiceRequest::getCreateTime).reversed());

            // 分页处理
            int total = requests.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<ServiceRequestDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = requests.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTOWithServiceInfo)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取用户服务请求列表失败，submitId: {}", submitId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 获取老人的服务请求列表（分页）
     */
    @Override
    public PageDTO<ServiceRequestDTO> getElderRequests(Integer elderId, Integer pageNum, Integer pageSize) {
        try {
            if (elderId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            List<ServiceRequest> requests = serviceRequestMapper.findByElderId(elderId);

            // 按创建时间倒序排序
            requests.sort(Comparator.comparing(ServiceRequest::getCreateTime).reversed());

            // 分页处理
            int total = requests.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<ServiceRequestDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = requests.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTOWithServiceInfo)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取老人服务请求列表失败，elderId: {}", elderId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 根据状态获取服务请求列表
     */
    @Override
    public List<ServiceRequestDTO> getRequestsByStatus(String status) {
        try {
            if (!StringUtils.hasText(status)) {
                return Collections.emptyList();
            }

            List<ServiceRequest> requests = serviceRequestMapper.findByStatus(status);

            return requests.stream()
                    .sorted(Comparator.comparing(ServiceRequest::getCreateTime).reversed())
                    .map(this::convertToDTOWithServiceInfo)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据状态获取服务请求列表失败，status: {}", status, e);
            return Collections.emptyList();
        }
    }

    /**
     * 根据类型获取服务请求列表
     */
    @Override
    public List<ServiceRequestDTO> getRequestsByType(String requestType) {
        try {
            if (!StringUtils.hasText(requestType)) {
                return Collections.emptyList();
            }

            List<ServiceRequest> requests = serviceRequestMapper.findByRequestType(requestType);

            return requests.stream()
                    .sorted(Comparator.comparing(ServiceRequest::getCreateTime).reversed())
                    .map(this::convertToDTOWithServiceInfo)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("根据类型获取服务请求列表失败，requestType: {}", requestType, e);
            return Collections.emptyList();
        }
    }

    /**
     * 分配员工给服务请求
     */
    @Override
    @Transactional
    public CommonDTO assignStaff(Integer requestId, Integer staffId) {
        try {
            if (requestId == null || staffId == null) {
                return CommonDTO.error("请求ID和员工ID不能为空");
            }

            // 检查服务请求是否存在
            Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
            if (!requestOpt.isPresent()) {
                return CommonDTO.error(404, "服务请求不存在");
            }

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (!staffOpt.isPresent()) {
                return CommonDTO.error(404, "员工不存在");
            }

            ServiceRequest request = requestOpt.get();

            // 检查是否可以分配员工
            if (!"pending".equals(request.getStatus()) && !"accepted".equals(request.getStatus())) {
                return CommonDTO.error("当前状态不允许分配员工");
            }

            // 分配员工
            int result = serviceRequestMapper.assignStaff(requestId, staffId);
            if (result <= 0) {
                return CommonDTO.error("分配员工失败");
            }

            // 更新状态为已接受
            if ("pending".equals(request.getStatus())) {
                serviceRequestMapper.updateStatus(requestId, "accepted");
                request.setStatus("accepted");
            }

            // 更新实体信息
            request.setAssignedStaffId(staffId);
            request.setUpdatedAt(LocalDateTime.now());

            Map<String, Object> data = new HashMap<>();
            data.put("requestId", requestId);
            data.put("staffId", staffId);
            data.put("staffName", staffOpt.get().getFullName());
            data.put("status", request.getStatus());

            return CommonDTO.success("员工分配成功", data);
        } catch (Exception e) {
            log.error("分配员工失败，requestId: {}, staffId: {}", requestId, staffId, e);
            throw new RuntimeException("分配员工失败：" + e.getMessage());
        }
    }

    /**
     * 更新服务请求状态
     */
    @Override
    @Transactional
    public CommonDTO updateRequestStatus(Integer requestId, String status) {
        try {
            if (requestId == null || !StringUtils.hasText(status)) {
                return CommonDTO.error("请求ID和状态不能为空");
            }

            // 检查服务请求是否存在
            Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
            if (!requestOpt.isPresent()) {
                return CommonDTO.error(404, "服务请求不存在");
            }

            ServiceRequest request = requestOpt.get();

            // 验证状态转换是否合法
            if (!isValidStatusTransition(request.getStatus(), status)) {
                return CommonDTO.error("状态转换不合法");
            }

            // 更新状态
            int result = serviceRequestMapper.updateStatus(requestId, status);
            if (result <= 0) {
                return CommonDTO.error("更新状态失败");
            }

            // 如果是完成状态，设置完成时间
            if ("completed".equals(status)) {
                request.setFinishTime(LocalDateTime.now());
            }

            // 更新实体信息
            request.setStatus(status);
            request.setUpdatedAt(LocalDateTime.now());

            // 如果是进行中状态，检查是否需要创建订单
            if ("in_progress".equals(status) && request.getAssignedStaffId() != null) {
                createOrderFromRequest(request);
            }

            return CommonDTO.success("状态更新成功");
        } catch (Exception e) {
            log.error("更新服务请求状态失败，requestId: {}, status: {}", requestId, status, e);
            throw new RuntimeException("更新服务请求状态失败：" + e.getMessage());
        }
    }

    /**
     * 完成服务请求
     */
    @Override
    @Transactional
    public CommonDTO completeRequest(Integer requestId, String remarks) {
        try {
            if (requestId == null) {
                return CommonDTO.error("请求ID不能为空");
            }

            // 检查服务请求是否存在
            Optional<ServiceRequest> requestOpt = serviceRequestMapper.findById(requestId);
            if (!requestOpt.isPresent()) {
                return CommonDTO.error(404, "服务请求不存在");
            }

            ServiceRequest request = requestOpt.get();

            // 检查是否可以完成
            if (!"in_progress".equals(request.getStatus())) {
                return CommonDTO.error("只有进行中的请求才能完成");
            }

            // 检查是否已分配员工
            if (request.getAssignedStaffId() == null) {
                return CommonDTO.error("未分配员工，无法完成请求");
            }

            // 更新为完成状态
            LocalDateTime now = LocalDateTime.now();
            int result = serviceRequestMapper.updateStatus(requestId, "completed");
            if (result <= 0) {
                return CommonDTO.error("完成请求失败");
            }

            // 更新实体信息
            request.setStatus("completed");
            request.setFinishTime(now);
            request.setUpdatedAt(now);

            // 如果有订单，更新订单状态
            Optional<Order> orderOpt = orderMapper.findByRequestId(requestId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                order.setFinishStatus("completed");
                order.setActualEndTime(now);
                order.setRemarks(remarks);
                order.setUpdatedAt(now);
                orderMapper.update(order);
            }

            // 更新员工评分
            updateStaffRating(request.getAssignedStaffId());

            return CommonDTO.success("服务请求已完成");
        } catch (Exception e) {
            log.error("完成服务请求失败，requestId: {}", requestId, e);
            throw new RuntimeException("完成服务请求失败：" + e.getMessage());
        }
    }

    /**
     * 获取待处理的服务请求
     */
    @Override
    public List<ServiceRequestDTO> getPendingRequests() {
        try {
            List<ServiceRequest> requests = serviceRequestMapper.findByStatus("pending");

            return requests.stream()
                    .sorted(Comparator.comparing(ServiceRequest::getCreateTime))
                    .map(this::convertToDTOWithServiceInfo)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取待处理服务请求失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 搜索服务请求（分页）
     */
    @Override
    public PageDTO<ServiceRequestDTO> searchRequests(String keyword, String status, LocalDateTime startTime, LocalDateTime endTime, Integer pageNum, Integer pageSize) {
        try {
            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            // 获取所有服务请求
            List<ServiceRequest> allRequests = serviceRequestMapper.findAll();

            // 过滤条件
            List<ServiceRequest> filteredRequests = allRequests.stream()
                    .filter(request -> {
                        // 状态过滤
                        if (StringUtils.hasText(status) && !status.equals(request.getStatus())) {
                            return false;
                        }

                        // 时间范围过滤
                        if (startTime != null && request.getCreateTime().isBefore(startTime)) {
                            return false;
                        }
                        if (endTime != null && request.getCreateTime().isAfter(endTime)) {
                            return false;
                        }

                        // 关键字搜索
                        if (StringUtils.hasText(keyword)) {
                            String searchKey = keyword.toLowerCase();
                            boolean matchDescription = request.getDescription() != null &&
                                    request.getDescription().toLowerCase().contains(searchKey);
                            boolean matchAddress = request.getAddress() != null &&
                                    request.getAddress().toLowerCase().contains(searchKey);
                            boolean matchId = request.getRequestId().toString().contains(searchKey);

                            return matchDescription || matchAddress || matchId;
                        }

                        return true;
                    })
                    .sorted(Comparator.comparing(ServiceRequest::getCreateTime).reversed())
                    .collect(Collectors.toList());

            // 分页处理
            int total = filteredRequests.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<ServiceRequestDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = filteredRequests.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTOWithServiceInfo)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("搜索服务请求失败，keyword: {}, status: {}", keyword, status, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 转换Entity为DTO
     */
    private ServiceRequestDTO convertToDTO(ServiceRequest request) {
        if (request == null) {
            return null;
        }

        ServiceRequestDTO dto = new ServiceRequestDTO();
        BeanUtils.copyProperties(request, dto);

        // 映射字段名
        dto.setRequirementDetail(request.getDescription());
        dto.setPreferredStartTime(request.getStartTime());
        dto.setPreferredEndTime(request.getEndTime());
        dto.setUpdateTime(request.getUpdatedAt());

        return dto;
    }

    /**
     * 转换Entity为DTO，并包含服务信息
     */
    private ServiceRequestDTO convertToDTOWithServiceInfo(ServiceRequest request) {
        ServiceRequestDTO dto = convertToDTO(request);

        if (dto != null && request.getServiceId() != null) {
            Optional<org.example.elder_system.entity.Service> serviceOpt = serviceMapper.findById(request.getServiceId());
            if (serviceOpt.isPresent()) {
                org.example.elder_system.entity.Service service = serviceOpt.get();
                dto.setServiceName(service.getServiceName());
                dto.setServiceTag(service.getServiceTag());
            }
        }

        return dto;
    }

    /**
     * 检查是否可以更新服务请求
     */
    private boolean canUpdateRequest(ServiceRequest request) {
        String status = request.getStatus();
        return "pending".equals(status) || "accepted".equals(status);
    }

    /**
     * 检查是否可以取消服务请求
     */
    private boolean canCancelRequest(ServiceRequest request) {
        String status = request.getStatus();
        return "pending".equals(status) || "accepted".equals(status) || "in_progress".equals(status);
    }

    /**
     * 验证状态转换是否合法
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // 定义允许的状态转换
        Map<String, List<String>> allowedTransitions = new HashMap<>();
        allowedTransitions.put("pending", Arrays.asList("accepted", "cancelled", "timeout"));
        allowedTransitions.put("accepted", Arrays.asList("in_progress", "cancelled", "timeout"));
        allowedTransitions.put("in_progress", Arrays.asList("completed", "cancelled"));
        allowedTransitions.put("completed", Collections.emptyList());
        allowedTransitions.put("cancelled", Collections.emptyList());
        allowedTransitions.put("timeout", Collections.emptyList());

        List<String> allowed = allowedTransitions.get(currentStatus);
        return allowed != null && allowed.contains(newStatus);
    }

    /**
     * 更新服务请求字段
     */
    private void updateRequestFields(ServiceRequest existing, ServiceRequestDTO updates) {
        if (updates.getElderId() != null) {
            existing.setElderId(updates.getElderId());
        }
        if (updates.getServiceId() != null) {
            existing.setServiceId(updates.getServiceId());
        }
        if (updates.getSubmitId() != null) {
            existing.setSubmitId(updates.getSubmitId());
        }

        if (StringUtils.hasText(updates.getRequirementDetail())) {
            existing.setDescription(updates.getRequirementDetail());
        }
        if (updates.getPreferredStartTime() != null) {
            existing.setStartTime(updates.getPreferredStartTime());
        }
        if (updates.getPreferredEndTime() != null) {
            existing.setEndTime(updates.getPreferredEndTime());
        }
        if (updates.getExpectedDuration() != null) {
            existing.setExpectedDuration(updates.getExpectedDuration());
        }
        if (StringUtils.hasText(updates.getAddress())) {
            existing.setAddress(updates.getAddress());
        }
    }

    /**
     * 从服务请求创建订单
     */
    private void createOrderFromRequest(ServiceRequest request) {
        try {
            // 检查是否已存在订单
            Optional<Order> existingOrderOpt = orderMapper.findByRequestId(request.getRequestId());
            if (existingOrderOpt.isPresent()) {
                return;
            }

            // 获取服务信息
            Optional<org.example.elder_system.entity.Service> serviceOpt = serviceMapper.findById(request.getServiceId());
            if (!serviceOpt.isPresent()) {
                log.warn("无法创建订单，服务不存在，serviceId: {}", request.getServiceId());
                return;
            }

            org.example.elder_system.entity.Service service = serviceOpt.get();

            // 创建订单
            Order order = new Order();
            order.setRequestId(request.getRequestId());
            order.setSubmitId(request.getSubmitId());
            order.setElderId(request.getElderId());
            order.setServiceId(request.getServiceId());
            order.setStaffId(request.getAssignedStaffId());
            order.setDescription(request.getDescription());
            order.setScheduledStartTime(request.getStartTime());
            order.setScheduledEndTime(request.getEndTime());
            order.setAllTime(request.getExpectedDuration());
            order.setLongdayTag(request.getLongdayTag());
            order.setDayOfWeek(request.getDayOfWeek());
            order.setDayStartTime(request.getDayStartTime());
            order.setDayEndTime(request.getDayEndTime());
            order.setUnitPrice(service.getBasePrice());

            // 计算总金额
            if (request.getExpectedDuration() != null && service.getBasePrice() != null) {
                BigDecimal totalMoney = service.getBasePrice().multiply(request.getExpectedDuration());
                order.setTotalMoney(totalMoney);
                order.setNowMoney(BigDecimal.ZERO);
            }

            order.setFinishStatus("not_started");
            order.setPaymentStatus("unpaid");
            order.setDiscountRate(BigDecimal.ZERO);
            order.setFinalAmount(order.getTotalMoney());
            order.setAddress(request.getAddress());
            order.setCreateTime(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            orderMapper.insert(order);

            log.info("从服务请求创建订单成功，requestId: {}, orderId: {}",
                    request.getRequestId(), order.getOrderId());
        } catch (Exception e) {
            log.error("从服务请求创建订单失败，requestId: {}", request.getRequestId(), e);
        }
    }

    /**
     * 更新员工评分
     */
    private void updateStaffRating(Integer staffId) {
        try {
            if (staffId != null) {
                Optional<Staff> staffOpt = staffMapper.findById(staffId);
                if (staffOpt.isPresent()) {
                    Staff staff = staffOpt.get();
                    // 模拟评分更新，实际应根据业务逻辑计算
                    BigDecimal newRating = staff.getRating().add(new BigDecimal("0.1"));
                    staffMapper.updateRating(staffId, newRating, staff.getRatingCount() + 1);
                }
            }
        } catch (Exception e) {
            log.error("更新员工评分失败，staffId: {}", staffId, e);
        }
    }
}