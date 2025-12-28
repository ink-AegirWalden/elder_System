package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.ServiceStaffList;
import org.example.elder_system.mapper.ServiceStaffListMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;

@Repository
public class ServiceStaffListMapperImpl implements ServiceStaffListMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ServiceStaffListMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(ServiceStaffList serviceStaffList) {
        String sql = "INSERT INTO service_staff_list (service_id, staff_id, proficiency_level, " +
                "certification_date, years_experience, is_primary, availability_status, " +
                "created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        Object[] params = {
                serviceStaffList.getServiceId(),
                serviceStaffList.getStaffId(),
                serviceStaffList.getProficiencyLevel() != null ? serviceStaffList.getProficiencyLevel() : "intermediate",
                serviceStaffList.getCertificationDate(),
                serviceStaffList.getYearsExperience(),
                serviceStaffList.getIsPrimary() != null ? serviceStaffList.getIsPrimary() : false,
                serviceStaffList.getAvailabilityStatus() != null ? serviceStaffList.getAvailabilityStatus() : "available"
        };

        int[] types = {
                Types.INTEGER,
                Types.INTEGER,
                Types.VARCHAR,
                Types.DATE,
                Types.INTEGER,
                Types.BOOLEAN,
                Types.VARCHAR
        };

        return jdbcTemplate.update(sql, params, types);
    }

    @Override
    public ServiceStaffList findByServiceAndStaff(Integer serviceId, Integer staffId) {
        String sql = "SELECT * FROM service_staff_list WHERE service_id = ? AND staff_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(ServiceStaffList.class),
                    serviceId, staffId
            );
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<ServiceStaffList> findByServiceId(Integer serviceId) {
        String sql = "SELECT * FROM service_staff_list WHERE service_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceStaffList.class), serviceId);
    }

    @Override
    public List<ServiceStaffList> findByStaffId(Integer staffId) {
        String sql = "SELECT * FROM service_staff_list WHERE staff_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceStaffList.class), staffId);
    }

    @Override
    public List<ServiceStaffList> findAvailableByServiceId(Integer serviceId) {
        String sql = "SELECT * FROM service_staff_list WHERE availability_status = 'available' " +
                "AND service_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceStaffList.class), serviceId);
    }

    @Override
    public int update(ServiceStaffList serviceStaffList) {
        String sql = "UPDATE service_staff_list SET proficiency_level = ?, " +
                "certification_date = ?, years_experience = ?, " +
                "is_primary = ?, availability_status = ?, " +
                "updated_at = NOW() WHERE service_id = ? AND staff_id = ?";

        Object[] params = {
                serviceStaffList.getProficiencyLevel(),
                serviceStaffList.getCertificationDate(),
                serviceStaffList.getYearsExperience(),
                serviceStaffList.getIsPrimary(),
                serviceStaffList.getAvailabilityStatus(),
                serviceStaffList.getServiceId(),
                serviceStaffList.getStaffId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public int delete(Integer serviceId, Integer staffId) {
        String sql = "DELETE FROM service_staff_list WHERE service_id = ? AND staff_id = ?";
        return jdbcTemplate.update(sql, serviceId, staffId);
    }

    @Override
    public int deleteByServiceId(Integer serviceId) {
        String sql = "DELETE FROM service_staff_list WHERE service_id = ?";
        return jdbcTemplate.update(sql, serviceId);
    }

    @Override
    public int deleteByStaffId(Integer staffId) {
        String sql = "DELETE FROM service_staff_list WHERE staff_id = ?";
        return jdbcTemplate.update(sql, staffId);
    }

    @Override
    public int updateAvailabilityStatus(Integer serviceId, Integer staffId, String availabilityStatus) {
        String sql = "UPDATE service_staff_list SET availability_status = ?, " +
                "updated_at = NOW() WHERE service_id = ? AND staff_id = ?";
        return jdbcTemplate.update(sql, availabilityStatus, serviceId, staffId);
    }
}