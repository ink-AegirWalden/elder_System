// ServiceRequestMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.ServiceRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRequestMapper extends BaseMapper<ServiceRequest, Integer> {

    List<ServiceRequest> findBySubmitId(Integer submitId);

    List<ServiceRequest> findByElderId(Integer elderId);

    List<ServiceRequest> findByServiceId(Integer serviceId);

    List<ServiceRequest> findByAssignedStaffId(Integer assignedStaffId);

    List<ServiceRequest> findByStatus(String status);

    List<ServiceRequest> findByRequestType(String requestType);

    List<ServiceRequest> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    int updateStatus(Integer requestId, String status);

    int assignStaff(Integer requestId, Integer assignedStaffId);

    int cancelRequest(Integer requestId, String cancelReason);
}