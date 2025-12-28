// ServiceRequestService.java
package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.ServiceRequestDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface ServiceRequestService {

    /**
     * 创建服务请求
     */
    CommonDTO createServiceRequest(ServiceRequestDTO requestDTO);

    /**
     * 更新服务请求
     */
    CommonDTO updateServiceRequest(Integer requestId, ServiceRequestDTO updateDTO);

    /**
     * 取消服务请求
     */
    CommonDTO cancelServiceRequest(Integer requestId, String reason);

    /**
     * 获取服务请求详情
     */
    CommonDTO getServiceRequest(Integer requestId);

    /**
     * 获取用户的服务请求
     */
    PageDTO<ServiceRequestDTO> getUserRequests(Integer submitId, Integer pageNum, Integer pageSize);

    /**
     * 获取老人的服务请求
     */
    PageDTO<ServiceRequestDTO> getElderRequests(Integer elderId, Integer pageNum, Integer pageSize);

    /**
     * 根据状态查询服务请求
     */
    List<ServiceRequestDTO> getRequestsByStatus(String status);

    /**
     * 根据类型查询服务请求
     */
    List<ServiceRequestDTO> getRequestsByType(String requestType);

    /**
     * 分配服务人员
     */
    CommonDTO assignStaff(Integer requestId, Integer staffId);

    /**
     * 更新请求状态
     */
    CommonDTO updateRequestStatus(Integer requestId, String status);

    /**
     * 完成服务请求
     */
    CommonDTO completeRequest(Integer requestId, String remarks);

    /**
     * 获取待处理的服务请求
     */
    List<ServiceRequestDTO> getPendingRequests();

    /**
     * 搜索服务请求
     */
    PageDTO<ServiceRequestDTO> searchRequests(String keyword, String status,
                                              LocalDateTime startTime, LocalDateTime endTime,
                                              Integer pageNum, Integer pageSize);
}