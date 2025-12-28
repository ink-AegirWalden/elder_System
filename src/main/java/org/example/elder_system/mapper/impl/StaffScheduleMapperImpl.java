package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.StaffSchedule;
import org.example.elder_system.mapper.StaffScheduleMapper;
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
public class StaffScheduleMapperImpl implements StaffScheduleMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public StaffScheduleMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(StaffSchedule staffSchedule) {
        String sql = "INSERT INTO staff_schedule (staff_id, service_id, busy_time_start, busy_time_end, " +
                "status, schedule_type, description, is_recurring, recurring_pattern, " +
                "created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, staffSchedule.getStaffId());

            if (staffSchedule.getServiceId() != null) {
                ps.setInt(2, staffSchedule.getServiceId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            ps.setTimestamp(3, java.sql.Timestamp.valueOf(staffSchedule.getBusyTimeStart()));
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(staffSchedule.getBusyTimeEnd()));
            ps.setString(5, staffSchedule.getStatus() != null ? staffSchedule.getStatus() : "busy");
            ps.setString(6, staffSchedule.getScheduleType() != null ? staffSchedule.getScheduleType() : "work");
            ps.setString(7, staffSchedule.getDescription());
            ps.setBoolean(8, staffSchedule.getIsRecurring() != null ? staffSchedule.getIsRecurring() : false);

            if (staffSchedule.getRecurringPattern() != null) {
                ps.setString(9, staffSchedule.getRecurringPattern());
            } else {
                ps.setNull(9, Types.VARCHAR);
            }

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            staffSchedule.setScheduleId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer scheduleId) {
        String sql = "DELETE FROM staff_schedule WHERE schedule_id = ?";
        return jdbcTemplate.update(sql, scheduleId);
    }

    @Override
    public int update(StaffSchedule staffSchedule) {
        String sql = "UPDATE staff_schedule SET staff_id = ?, service_id = ?, " +
                "busy_time_start = ?, busy_time_end = ?, status = ?, schedule_type = ?, " +
                "description = ?, is_recurring = ?, recurring_pattern = ?, " +
                "updated_at = NOW() WHERE schedule_id = ?";

        Object[] params = {
                staffSchedule.getStaffId(),
                staffSchedule.getServiceId(),
                staffSchedule.getBusyTimeStart(),
                staffSchedule.getBusyTimeEnd(),
                staffSchedule.getStatus(),
                staffSchedule.getScheduleType(),
                staffSchedule.getDescription(),
                staffSchedule.getIsRecurring(),
                staffSchedule.getRecurringPattern(),
                staffSchedule.getScheduleId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<StaffSchedule> findById(Integer scheduleId) {
        String sql = "SELECT * FROM staff_schedule WHERE schedule_id = ?";
        try {
            StaffSchedule schedule = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(StaffSchedule.class),
                    scheduleId
            );
            return Optional.ofNullable(schedule);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<StaffSchedule> findAll() {
        String sql = "SELECT * FROM staff_schedule ORDER BY busy_time_start";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(StaffSchedule.class));
    }

    @Override
    public List<StaffSchedule> findByStaffId(Integer staffId) {
        String sql = "SELECT * FROM staff_schedule WHERE staff_id = ? ORDER BY busy_time_start";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(StaffSchedule.class), staffId);
    }

    @Override
    public List<StaffSchedule> findByServiceId(Integer serviceId) {
        String sql = "SELECT * FROM staff_schedule WHERE service_id = ? ORDER BY busy_time_start";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(StaffSchedule.class), serviceId);
    }

    @Override
    public List<StaffSchedule> findByStatus(String status) {
        String sql = "SELECT * FROM staff_schedule WHERE status = ? ORDER BY busy_time_start";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(StaffSchedule.class), status);
    }

    @Override
    public List<StaffSchedule> findByStaffAndTimeRange(Integer staffId, LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM staff_schedule WHERE staff_id = ? " +
                "AND busy_time_start >= ? AND busy_time_end <= ? " +
                "ORDER BY busy_time_start";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(StaffSchedule.class),
                staffId,
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public List<StaffSchedule> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM staff_schedule WHERE busy_time_start >= ? " +
                "AND busy_time_end <= ? ORDER BY staff_id, busy_time_start";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(StaffSchedule.class),
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public List<StaffSchedule> findRecurringSchedules() {
        String sql = "SELECT * FROM staff_schedule WHERE is_recurring = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(StaffSchedule.class));
    }

    @Override
    public int deleteByStaffId(Integer staffId) {
        String sql = "DELETE FROM staff_schedule WHERE staff_id = ?";
        return jdbcTemplate.update(sql, staffId);
    }
}