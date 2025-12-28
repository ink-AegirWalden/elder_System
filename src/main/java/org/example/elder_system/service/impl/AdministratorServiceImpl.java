package org.example.elder_system.service.impl;

import org.example.elder_system.entity.Administrator;
import org.example.elder_system.mapper.AdministratorMapper;
import org.example.elder_system.service.AdministratorService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AdministratorServiceImpl implements AdministratorService {

    @Autowired
    private AdministratorMapper administratorMapper;

    @Override
    public CommonDTO getAdministrator(Integer administratorId) {
        if (administratorId == null || administratorId <= 0) {
            return CommonDTO.error("管理员ID不能为空且必须大于0");
        }

        Optional<Administrator> adminOpt = administratorMapper.findById(administratorId);
        if (adminOpt.isPresent()) {
            return CommonDTO.success("查询成功", adminOpt.get());
        } else {
            return CommonDTO.error(404, "未找到管理员信息");
        }
    }

    @Override
    public PageDTO<Administrator> getAllAdministrators(Integer pageNum, Integer pageSize) {
        // 参数验证和默认值设置
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10; // 默认每页10条
        }

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 查询总数
        Long total = administratorMapper.countAll();

        // 查询分页数据
        List<Administrator> list;
        if (total > 0 && offset < total) {
            list = administratorMapper.findAllWithPagination(offset, pageSize);
        } else {
            list = List.of();
        }

        return new PageDTO<>(pageNum, pageSize, total, list);
    }


    @Override
    public CommonDTO createAdministrator(Administrator administrator) {
        // 参数验证
        if (administrator.getUserId() == null || administrator.getUserId() <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        // 检查是否已存在该用户的管理员记录
        Optional<Administrator> existingAdmin = administratorMapper.findByUserId(administrator.getUserId());
        if (existingAdmin.isPresent()) {
            return CommonDTO.error("该用户已是管理员");
        }

        // 设置默认值
        if (!StringUtils.hasText(administrator.getRoleLevel())) {
            administrator.setRoleLevel("normal");
        }

        // 插入数据
        int result = administratorMapper.insert(administrator);
        if (result > 0) {
            return CommonDTO.success("创建管理员成功", administrator);
        } else {
            return CommonDTO.error("创建管理员失败");
        }
    }

    @Override
    public CommonDTO updateAdministrator(Integer administratorId, Administrator administrator) {
        // 参数验证
        if (administratorId == null || administratorId <= 0) {
            return CommonDTO.error("管理员ID不能为空且必须大于0");
        }

        // 检查管理员是否存在
        Optional<Administrator> existingAdminOpt = administratorMapper.findById(administratorId);
        if (!existingAdminOpt.isPresent()) {
            return CommonDTO.error(404, "管理员不存在");
        }

        Administrator existingAdmin = existingAdminOpt.get();

        // 更新字段（只更新允许修改的字段）
        if (StringUtils.hasText(administrator.getDepartment())) {
            existingAdmin.setDepartment(administrator.getDepartment());
        }

        if (StringUtils.hasText(administrator.getRoleLevel())) {
            existingAdmin.setRoleLevel(administrator.getRoleLevel());
        }

        // 执行更新
        int result = administratorMapper.update(existingAdmin);
        if (result > 0) {
            return CommonDTO.success("更新管理员成功", existingAdmin);
        } else {
            return CommonDTO.error("更新管理员失败");
        }
    }

    @Override
    public CommonDTO deleteAdministrator(Integer administratorId) {
        if (administratorId == null || administratorId <= 0) {
            return CommonDTO.error("管理员ID不能为空且必须大于0");
        }

        // 检查管理员是否存在
        Optional<Administrator> existingAdminOpt = administratorMapper.findById(administratorId);
        if (!existingAdminOpt.isPresent()) {
            return CommonDTO.error(404, "管理员不存在");
        }

        int result = administratorMapper.delete(administratorId);
        if (result > 0) {
            return CommonDTO.success("删除管理员成功", null);
        } else {
            return CommonDTO.error("删除管理员失败");
        }
    }

    @Override
    public CommonDTO getAdministratorByUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            return CommonDTO.error("用户ID不能为空且必须大于0");
        }

        Optional<Administrator> adminOpt = administratorMapper.findByUserId(userId);
        if (adminOpt.isPresent()) {
            return CommonDTO.success("查询成功", adminOpt.get());
        } else {
            return CommonDTO.error(404, "未找到该用户的管理员信息");
        }
    }

    @Override
    public List<Administrator> getAdministratorsByRoleLevel(String roleLevel) {
        if (!StringUtils.hasText(roleLevel)) {
            roleLevel = "normal"; // 默认查询普通管理员
        }
        return administratorMapper.findByRoleLevel(roleLevel);
    }

    @Override
    public CommonDTO checkAdminPermission(Integer administratorId, String permission) {
        if (administratorId == null || administratorId <= 0) {
            return CommonDTO.error("管理员ID不能为空且必须大于0");
        }

        if (!StringUtils.hasText(permission)) {
            return CommonDTO.error("权限参数不能为空");
        }

        // 这里实现权限检查逻辑
        // 根据实际业务需求，可以从数据库或缓存中检查权限

        Optional<Administrator> adminOpt = administratorMapper.findById(administratorId);
        if (!adminOpt.isPresent()) {
            return CommonDTO.error(404, "管理员不存在");
        }

        Administrator admin = adminOpt.get();

        // 简单的权限检查示例：根据角色等级判断
        boolean hasPermission = checkPermissionByRoleLevel(admin.getRoleLevel(), permission);

        Map<String, Object> result = new HashMap<>();
        result.put("administratorId", administratorId);
        result.put("permission", permission);
        result.put("hasPermission", hasPermission);

        if (hasPermission) {
            return CommonDTO.success("权限检查通过", result);
        } else {
            return CommonDTO.error(403, "无此权限");
        }
    }

    @Override
    public CommonDTO getAdminDashboardData(Integer administratorId) {
        if (administratorId == null || administratorId <= 0) {
            return CommonDTO.error("管理员ID不能为空且必须大于0");
        }

        // 检查管理员是否存在
        Optional<Administrator> adminOpt = administratorMapper.findById(administratorId);
        if (!adminOpt.isPresent()) {
            return CommonDTO.error(404, "管理员不存在");
        }

        // 这里实现获取仪表板数据的逻辑
        // 可以根据实际业务需求从多个表查询数据

        Map<String, Object> dashboardData = new HashMap<>();

        // 示例数据
        dashboardData.put("administratorInfo", adminOpt.get());
        dashboardData.put("totalUsers", 100); // 应查询数据库
        dashboardData.put("activeUsers", 85); // 应查询数据库
        dashboardData.put("pendingApprovals", 5); // 应查询数据库
        dashboardData.put("systemStatus", "正常运行");

        return CommonDTO.success("获取仪表板数据成功", dashboardData);
    }

    /**
     * 根据角色等级检查权限（示例方法）
     * @param roleLevel 角色等级
     * @param permission 权限标识
     * @return 是否有权限
     */
    private boolean checkPermissionByRoleLevel(String roleLevel, String permission) {
        // 简单的权限映射逻辑
        Map<String, List<String>> rolePermissions = new HashMap<>();
        rolePermissions.put("super", List.of("all", "user_manage", "data_view", "system_config"));
        rolePermissions.put("admin", List.of("user_manage", "data_view"));
        rolePermissions.put("normal", List.of("data_view"));

        List<String> permissions = rolePermissions.getOrDefault(roleLevel, List.of("data_view"));
        return permissions.contains(permission) || permissions.contains("all");
    }
}