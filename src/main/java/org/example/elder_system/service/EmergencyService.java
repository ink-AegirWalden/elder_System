package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.EmergencyCallDTO;
import org.example.elder_system.service.dto.EmergencyResponseDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface EmergencyService {

    CommonDTO recordEmergencyCall(EmergencyCallDTO callDTO);
    CommonDTO assignEmergencyStaff(Integer logId, Integer staffId);
    CommonDTO updateEmergencyResponse(Integer responseId, EmergencyResponseDTO updateDTO);
    CommonDTO completeEmergencyResponse(Integer responseId, String remarks);
    CommonDTO getEmergencyCall(Integer logId);
    PageDTO<EmergencyCallDTO> getEmergencyCalls(Integer elderId, Integer pageNum, Integer pageSize);
    List<EmergencyCallDTO> getRecentEmergencyCalls(Integer hours);
    CommonDTO getEmergencyStatistics(LocalDateTime startTime, LocalDateTime endTime);
    List<EmergencyResponseDTO> getStaffResponses(Integer staffId);
    List<EmergencyCallDTO> getUnhandledEmergencyCalls();
}