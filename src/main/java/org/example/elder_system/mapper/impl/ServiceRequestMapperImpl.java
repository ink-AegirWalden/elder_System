// ServiceRequestMapperImpl.java
package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.ServiceRequest;
import org.example.elder_system.mapper.ServiceRequestMapper;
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
public class ServiceRequestMapperImpl implements ServiceRequestMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ServiceRequestMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(ServiceRequest serviceRequest) {
        String sql = "INSERT INTO service_request (submit_id, elder_id, service_id, request_type, " +
                "description, start_time, end_time, longday_tag, day_of_week, day_start_time, " +
                "day_end_time, expected_duration, status, priority, assigned_staff_id, " +
                "create_time, finish_time, cancel_reason, updated_at, address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, NOW(), ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, serviceRequest.getSubmitId());
            ps.setInt(2, serviceRequest.getElderId());
            ps.setInt(3, serviceRequest.getServiceId());
            ps.setString(4, serviceRequest.getRequestType() != null ? serviceRequest.getRequestType() : "short_term");
            ps.setString(5, serviceRequest.getDescription());

            if (serviceRequest.getStartTime() != null) {
                ps.setTimestamp(6, java.sql.Timestamp.valueOf(serviceRequest.getStartTime()));
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }

            if (serviceRequest.getEndTime() != null) {
                ps.setTimestamp(7, java.sql.Timestamp.valueOf(serviceRequest.getEndTime()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            ps.setBoolean(8, serviceRequest.getLongdayTag() != null ? serviceRequest.getLongdayTag() : false);

            if (serviceRequest.getDayOfWeek() != null) {
                ps.setInt(9, serviceRequest.getDayOfWeek());
            } else {
                ps.setNull(9, Types.TINYINT);
            }

            if (serviceRequest.getDayStartTime() != null) {
                ps.setTime(10, java.sql.Time.valueOf(serviceRequest.getDayStartTime()));
            } else {
                ps.setNull(10, Types.TIME);
            }

            if (serviceRequest.getDayEndTime() != null) {
                ps.setTime(11, java.sql.Time.valueOf(serviceRequest.getDayEndTime()));
            } else {
                ps.setNull(11, Types.TIME);
            }

            ps.setBigDecimal(12, serviceRequest.getExpectedDuration());
            ps.setString(13, serviceRequest.getStatus() != null ? serviceRequest.getStatus() : "pending");
            ps.setString(14, serviceRequest.getPriority() != null ? serviceRequest.getPriority() : "medium");

            if (serviceRequest.getAssignedStaffId() != null) {
                ps.setInt(15, serviceRequest.getAssignedStaffId());
            } else {
                ps.setNull(15, Types.INTEGER);
            }

            if (serviceRequest.getFinishTime() != null) {
                ps.setTimestamp(16, java.sql.Timestamp.valueOf(serviceRequest.getFinishTime()));
            } else {
                ps.setNull(16, Types.TIMESTAMP);
            }

            ps.setString(17, serviceRequest.getCancelReason());
            ps.setString(18, serviceRequest.getAddress());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            serviceRequest.setRequestId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer requestId) {
        String sql = "DELETE FROM service_request WHERE request_id = ?";
        return jdbcTemplate.update(sql, requestId);
    }

    @Override
    public int update(ServiceRequest serviceRequest) {
        // 简化版更新，实际应用中可能需要更复杂的更新逻辑
        String sql = "UPDATE service_request SET description = ?, status = ?, updated_at = NOW() " +
                "WHERE request_id = ?";
        return jdbcTemplate.update(sql,
                serviceRequest.getDescription(),
                serviceRequest.getStatus(),
                serviceRequest.getRequestId()
        );
    }

    @Override
    public Optional<ServiceRequest> findById(Integer requestId) {
        String sql = "SELECT * FROM service_request WHERE request_id = ?";
        try {
            ServiceRequest serviceRequest = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(ServiceRequest.class),
                    requestId
            );
            return Optional.ofNullable(serviceRequest);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<ServiceRequest> findAll() {
        String sql = "SELECT * FROM service_request ORDER BY request_id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class));
    }

    @Override
    public List<ServiceRequest> findBySubmitId(Integer submitId) {
        String sql = "SELECT * FROM service_request WHERE submit_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class), submitId);
    }

    @Override
    public List<ServiceRequest> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM service_request WHERE elder_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class), elderId);
    }

    @Override
    public List<ServiceRequest> findByServiceId(Integer serviceId) {
        String sql = "SELECT * FROM service_request WHERE service_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class), serviceId);
    }

    @Override
    public List<ServiceRequest> findByAssignedStaffId(Integer assignedStaffId) {
        String sql = "SELECT * FROM service_request WHERE assigned_staff_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class), assignedStaffId);
    }

    @Override
    public List<ServiceRequest> findByStatus(String status) {
        String sql = "SELECT * FROM service_request WHERE status = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class), status);
    }

    @Override
    public List<ServiceRequest> findByRequestType(String requestType) {
        String sql = "SELECT * FROM service_request WHERE request_type = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ServiceRequest.class), requestType);
    }

    @Override
    public List<ServiceRequest> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM service_request WHERE start_time >= ? AND end_time <= ? " +
                "ORDER BY start_time";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(ServiceRequest.class),
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public int updateStatus(Integer requestId, String status) {
        String sql = "UPDATE service_request SET status = ?, updated_at = NOW() " +
                "WHERE request_id = ?";
        return jdbcTemplate.update(sql, status, requestId);
    }

    @Override
    public int assignStaff(Integer requestId, Integer assignedStaffId) {
        String sql = "UPDATE service_request SET assigned_staff_id = ?, " +
                "status = 'accepted', updated_at = NOW() WHERE request_id = ?";
        return jdbcTemplate.update(sql, assignedStaffId, requestId);
    }

    @Override
    public int cancelRequest(Integer requestId, String cancelReason) {
        String sql = "UPDATE service_request SET cancel_reason = ?, " +
                "status = 'cancelled', updated_at = NOW() WHERE request_id = ?";
        return jdbcTemplate.update(sql, cancelReason, requestId);
    }
}