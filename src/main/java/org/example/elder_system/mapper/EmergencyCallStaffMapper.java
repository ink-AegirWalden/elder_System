// EmergencyCallStaffMapper.java
package org.example.elder_system.mapper;

import org.example.elder_system.entity.EmergencyCallStaff;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmergencyCallStaffMapper extends BaseMapper<EmergencyCallStaff, Integer> {

    List<EmergencyCallStaff> findByLogId(Integer logId);

    List<EmergencyCallStaff> findByStaffId(Integer staffId);

    List<EmergencyCallStaff> findByElderId(Integer elderId);

    List<EmergencyCallStaff> findByStaffStatus(String staffStatus);

    List<EmergencyCallStaff> findByFinishStatus(Boolean finishStatus);

    int updateStaffStatus(Integer responseId, String staffStatus);

    int completeResponse(Integer responseId);
}