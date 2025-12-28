package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.EmergencyCallStaff;
import org.example.elder_system.mapper.EmergencyCallStaffMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Repository
public class EmergencyCallStaffMapperImpl implements EmergencyCallStaffMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public EmergencyCallStaffMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(EmergencyCallStaff emergencyCallStaff) {
        String sql = "INSERT INTO emergency_call_staff (log_id, staff_id, elder_id, staff_status, " +
                "elder_status, finish_status, dispatch_time, arrival_time, completion_time, " +
                "call_address, remarks, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, emergencyCallStaff.getLogId());
            ps.setInt(2, emergencyCallStaff.getStaffId());
            ps.setInt(3, emergencyCallStaff.getElderId());
            ps.setString(4, emergencyCallStaff.getStaffStatus() != null ? emergencyCallStaff.getStaffStatus() : "not_dispatched");
            ps.setString(5, emergencyCallStaff.getElderStatus() != null ? emergencyCallStaff.getElderStatus() : "medium");
            ps.setBoolean(6, emergencyCallStaff.getFinishStatus() != null ? emergencyCallStaff.getFinishStatus() : false);

            if (emergencyCallStaff.getDispatchTime() != null) {
                ps.setTimestamp(7, java.sql.Timestamp.valueOf(emergencyCallStaff.getDispatchTime()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            if (emergencyCallStaff.getArrivalTime() != null) {
                ps.setTimestamp(8, java.sql.Timestamp.valueOf(emergencyCallStaff.getArrivalTime()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }

            if (emergencyCallStaff.getCompletionTime() != null) {
                ps.setTimestamp(9, java.sql.Timestamp.valueOf(emergencyCallStaff.getCompletionTime()));
            } else {
                ps.setNull(9, Types.TIMESTAMP);
            }

            ps.setString(10, emergencyCallStaff.getCallAddress());
            ps.setString(11, emergencyCallStaff.getRemarks());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            emergencyCallStaff.setResponseId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer responseId) {
        String sql = "DELETE FROM emergency_call_staff WHERE response_id = ?";
        return jdbcTemplate.update(sql, responseId);
    }

    @Override
    public int update(EmergencyCallStaff emergencyCallStaff) {
        String sql = "UPDATE emergency_call_staff SET staff_status = ?, elder_status = ?, " +
                "finish_status = ?, dispatch_time = ?, arrival_time = ?, completion_time = ?, " +
                "call_address = ?, remarks = ?, updated_at = NOW() WHERE response_id = ?";

        Object[] params = {
                emergencyCallStaff.getStaffStatus(),
                emergencyCallStaff.getElderStatus(),
                emergencyCallStaff.getFinishStatus(),
                emergencyCallStaff.getDispatchTime(),
                emergencyCallStaff.getArrivalTime(),
                emergencyCallStaff.getCompletionTime(),
                emergencyCallStaff.getCallAddress(),
                emergencyCallStaff.getRemarks(),
                emergencyCallStaff.getResponseId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<EmergencyCallStaff> findById(Integer responseId) {
        String sql = "SELECT * FROM emergency_call_staff WHERE response_id = ?";
        try {
            EmergencyCallStaff ecs = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(EmergencyCallStaff.class),
                    responseId
            );
            return Optional.ofNullable(ecs);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<EmergencyCallStaff> findAll() {
        String sql = "SELECT * FROM emergency_call_staff ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallStaff.class));
    }

    @Override
    public List<EmergencyCallStaff> findByLogId(Integer logId) {
        String sql = "SELECT * FROM emergency_call_staff WHERE log_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallStaff.class), logId);
    }

    @Override
    public List<EmergencyCallStaff> findByStaffId(Integer staffId) {
        String sql = "SELECT * FROM emergency_call_staff WHERE staff_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallStaff.class), staffId);
    }

    @Override
    public List<EmergencyCallStaff> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM emergency_call_staff WHERE elder_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallStaff.class), elderId);
    }

    @Override
    public List<EmergencyCallStaff> findByStaffStatus(String staffStatus) {
        String sql = "SELECT * FROM emergency_call_staff WHERE staff_status = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallStaff.class), staffStatus);
    }

    @Override
    public List<EmergencyCallStaff> findByFinishStatus(Boolean finishStatus) {
        String sql = "SELECT * FROM emergency_call_staff WHERE finish_status = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallStaff.class), finishStatus);
    }

    @Override
    public int updateStaffStatus(Integer responseId, String staffStatus) {
        String sql = "UPDATE emergency_call_staff SET staff_status = ?, updated_at = NOW() " +
                "WHERE response_id = ?";
        return jdbcTemplate.update(sql, staffStatus, responseId);
    }

    @Override
    public int completeResponse(Integer responseId) {
        String sql = "UPDATE emergency_call_staff SET finish_status = true, completion_time = NOW(), " +
                "updated_at = NOW() WHERE response_id = ?";
        return jdbcTemplate.update(sql, responseId);
    }
}