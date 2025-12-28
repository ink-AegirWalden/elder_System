// StaffService.java
package org.example.elder_system.service;


import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.StaffDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface StaffService {

    /**
     * 获取员工信息
     */
    CommonDTO getStaffInfo(Integer staffId);

    /**
     * 获取所有员工
     */
    PageDTO<StaffDTO> getAllStaff(Integer pageNum, Integer pageSize);

    /**
     * 根据状态查询员工
     */
    List<StaffDTO> getStaffByStatus(String status);

    /**
     * 查询空闲员工
     */
    List<StaffDTO> getAvailableStaff();

    /**
     * 查询认证员工
     */
    List<StaffDTO> getCertifiedStaff();

    /**
     * 更新员工状态
     */
    CommonDTO updateStaffStatus(Integer staffId, String status);

    /**
     * 更新员工评分
     */
    CommonDTO updateStaffRating(Integer staffId, Integer rating);

    /**
     * 获取员工统计数据
     */
    CommonDTO getStaffStatistics(Integer staffId);

    /**
     * 搜索员工
     */
    PageDTO<StaffDTO> searchStaff(String keyword, Integer pageNum, Integer pageSize);
}