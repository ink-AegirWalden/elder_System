// AdministratorService.java - 修正版本
package org.example.elder_system.service;

import org.example.elder_system.entity.Administrator;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import java.util.List;

public interface AdministratorService {
    // 基本CRUD
    CommonDTO getAdministrator(Integer administratorId);
    PageDTO<Administrator> getAllAdministrators(Integer pageNum, Integer pageSize);
    CommonDTO createAdministrator(Administrator administrator);
    CommonDTO updateAdministrator(Integer administratorId, Administrator administrator);
    CommonDTO deleteAdministrator(Integer administratorId);

    // 查询方法
    CommonDTO getAdministratorByUserId(Integer userId);
    List<Administrator> getAdministratorsByRoleLevel(String roleLevel);

    // 权限验证
    CommonDTO checkAdminPermission(Integer administratorId, String permission);
    CommonDTO getAdminDashboardData(Integer administratorId);
}