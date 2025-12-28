package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.EmergencyCallLog;
import org.example.elder_system.mapper.EmergencyCallLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class EmergencyCallLogMapperImpl implements EmergencyCallLogMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public EmergencyCallLogMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(EmergencyCallLog emergencyCallLog) {
        String sql = "INSERT INTO emergency_call_log (elder_id, called_phone, phone_status, call_time, " +
                "answer_time, call_duration, call_address, device_id, emergency_level, handled_by, " +
                "notes, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, emergencyCallLog.getElderId());
            ps.setString(2, emergencyCallLog.getCalledPhone());
            ps.setString(3, emergencyCallLog.getPhoneStatus());
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(emergencyCallLog.getCallTime()));

            if (emergencyCallLog.getAnswerTime() != null) {
                ps.setTimestamp(5, java.sql.Timestamp.valueOf(emergencyCallLog.getAnswerTime()));
            } else {
                ps.setNull(5, Types.TIMESTAMP);
            }

            if (emergencyCallLog.getCallDuration() != null) {
                ps.setInt(6, emergencyCallLog.getCallDuration());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            ps.setString(7, emergencyCallLog.getCallAddress());
            ps.setString(8, emergencyCallLog.getDeviceId());
            ps.setString(9, emergencyCallLog.getEmergencyLevel() != null ? emergencyCallLog.getEmergencyLevel() : "medium");

            if (emergencyCallLog.getHandledBy() != null) {
                ps.setInt(10, emergencyCallLog.getHandledBy());
            } else {
                ps.setNull(10, Types.INTEGER);
            }

            ps.setString(11, emergencyCallLog.getNotes());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            emergencyCallLog.setLogId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer logId) {
        String sql = "DELETE FROM emergency_call_log WHERE log_id = ?";
        return jdbcTemplate.update(sql, logId);
    }

    @Override
    public int update(EmergencyCallLog emergencyCallLog) {
        String sql = "UPDATE emergency_call_log SET called_phone = ?, phone_status = ?, " +
                "answer_time = ?, call_duration = ?, call_address = ?, device_id = ?, " +
                "emergency_level = ?, handled_by = ?, notes = ? WHERE log_id = ?";

        Object[] params = {
                emergencyCallLog.getCalledPhone(),
                emergencyCallLog.getPhoneStatus(),
                emergencyCallLog.getAnswerTime(),
                emergencyCallLog.getCallDuration(),
                emergencyCallLog.getCallAddress(),
                emergencyCallLog.getDeviceId(),
                emergencyCallLog.getEmergencyLevel(),
                emergencyCallLog.getHandledBy(),
                emergencyCallLog.getNotes(),
                emergencyCallLog.getLogId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<EmergencyCallLog> findById(Integer logId) {
        String sql = "SELECT * FROM emergency_call_log WHERE log_id = ?";
        try {
            EmergencyCallLog log = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(EmergencyCallLog.class),
                    logId
            );
            return Optional.ofNullable(log);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<EmergencyCallLog> findAll() {
        String sql = "SELECT * FROM emergency_call_log ORDER BY call_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallLog.class));
    }

    @Override
    public List<EmergencyCallLog> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM emergency_call_log WHERE elder_id = ? ORDER BY call_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallLog.class), elderId);
    }

    @Override
    public List<EmergencyCallLog> findByEmergencyLevel(String emergencyLevel) {
        String sql = "SELECT * FROM emergency_call_log WHERE emergency_level = ? ORDER BY call_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallLog.class), emergencyLevel);
    }

    @Override
    public List<EmergencyCallLog> findByHandledBy(Integer handledBy) {
        String sql = "SELECT * FROM emergency_call_log WHERE handled_by = ? ORDER BY call_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EmergencyCallLog.class), handledBy);
    }

    @Override
    public List<EmergencyCallLog> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM emergency_call_log WHERE call_time >= ? " +
                "AND call_time <= ? ORDER BY call_time DESC";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(EmergencyCallLog.class),
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public int countRecentCallsByElderId(Integer elderId) {
        String sql = "SELECT COUNT(*) FROM emergency_call_log WHERE elder_id = ? " +
                "AND call_time >= DATE_SUB(NOW(), INTERVAL 30 DAY)";
        return jdbcTemplate.queryForObject(sql, Integer.class, elderId);
    }
}