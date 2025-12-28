// OrderMapperImpl.java
package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Order;
import org.example.elder_system.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderMapperImpl implements OrderMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public OrderMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Order order) {
        String sql = "INSERT INTO `order` (request_id, submit_id, elder_id, service_id, staff_id, " +
                "description, scheduled_start_time, scheduled_end_time, actual_start_time, " +
                "actual_end_time, all_time, longday_tag, day_of_week, day_start_time, " +
                "day_end_time, unit_price, total_money, now_money, finish_status, discount_rate, " +
                "payment_status, remarks, create_time, updated_at, address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, order.getRequestId());
            ps.setInt(2, order.getSubmitId());
            ps.setInt(3, order.getElderId());
            ps.setInt(4, order.getServiceId());
            ps.setInt(5, order.getStaffId());
            ps.setString(6, order.getDescription());
            ps.setTimestamp(7, java.sql.Timestamp.valueOf(order.getScheduledStartTime()));
            ps.setTimestamp(8, java.sql.Timestamp.valueOf(order.getScheduledEndTime()));

            if (order.getActualStartTime() != null) {
                ps.setTimestamp(9, java.sql.Timestamp.valueOf(order.getActualStartTime()));
            } else {
                ps.setNull(9, Types.TIMESTAMP);
            }

            if (order.getActualEndTime() != null) {
                ps.setTimestamp(10, java.sql.Timestamp.valueOf(order.getActualEndTime()));
            } else {
                ps.setNull(10, Types.TIMESTAMP);
            }

            ps.setBigDecimal(11, order.getAllTime());
            ps.setBoolean(12, order.getLongdayTag() != null ? order.getLongdayTag() : false);

            if (order.getDayOfWeek() != null) {
                ps.setInt(13, order.getDayOfWeek());
            } else {
                ps.setNull(13, Types.TINYINT);
            }

            if (order.getDayStartTime() != null) {
                ps.setTime(14, java.sql.Time.valueOf(order.getDayStartTime()));
            } else {
                ps.setNull(14, Types.TIME);
            }

            if (order.getDayEndTime() != null) {
                ps.setTime(15, java.sql.Time.valueOf(order.getDayEndTime()));
            } else {
                ps.setNull(15, Types.TIME);
            }

            ps.setBigDecimal(16, order.getUnitPrice());
            ps.setBigDecimal(17, order.getTotalMoney());
            ps.setBigDecimal(18, order.getNowMoney() != null ? order.getNowMoney() : BigDecimal.ZERO);
            ps.setString(19, order.getFinishStatus() != null ? order.getFinishStatus() : "not_started");
            ps.setBigDecimal(20, order.getDiscountRate() != null ? order.getDiscountRate() : BigDecimal.ONE);
            ps.setString(21, order.getPaymentStatus() != null ? order.getPaymentStatus() : "unpaid");
            ps.setString(22, order.getRemarks());
            ps.setString(23, order.getAddress());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            order.setOrderId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer orderId) {
        String sql = "DELETE FROM `order` WHERE order_id = ?";
        return jdbcTemplate.update(sql, orderId);
    }

    @Override
    public int update(Order order) {
        // 简化版更新
        String sql = "UPDATE `order` SET remarks = ?, updated_at = NOW() WHERE order_id = ?";
        return jdbcTemplate.update(sql, order.getRemarks(), order.getOrderId());
    }

    @Override
    public Optional<Order> findById(Integer orderId) {
        String sql = "SELECT * FROM `order` WHERE order_id = ?";
        try {
            Order order = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Order.class),
                    orderId
            );
            return Optional.ofNullable(order);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM `order` ORDER BY order_id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class));
    }

    @Override
    public Optional<Order> findByRequestId(Integer requestId) {
        String sql = "SELECT * FROM `order` WHERE request_id = ?";
        try {
            Order order = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Order.class),
                    requestId
            );
            return Optional.ofNullable(order);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Order> findBySubmitId(Integer submitId) {
        String sql = "SELECT * FROM `order` WHERE submit_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class), submitId);
    }

    @Override
    public List<Order> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM `order` WHERE elder_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class), elderId);
    }

    @Override
    public List<Order> findByStaffId(Integer staffId) {
        String sql = "SELECT * FROM `order` WHERE staff_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class), staffId);
    }

    @Override
    public List<Order> findByServiceId(Integer serviceId) {
        String sql = "SELECT * FROM `order` WHERE service_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class), serviceId);
    }

    @Override
    public List<Order> findByFinishStatus(String finishStatus) {
        String sql = "SELECT * FROM `order` WHERE finish_status = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class), finishStatus);
    }

    @Override
    public List<Order> findByPaymentStatus(String paymentStatus) {
        String sql = "SELECT * FROM `order` WHERE payment_status = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Order.class), paymentStatus);
    }

    @Override
    public List<Order> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM `order` WHERE scheduled_start_time >= ? " +
                "AND scheduled_end_time <= ? ORDER BY scheduled_start_time";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(Order.class),
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public int updateFinishStatus(Integer orderId, String finishStatus) {
        String sql = "UPDATE `order` SET finish_status = ?, updated_at = NOW() WHERE order_id = ?";
        return jdbcTemplate.update(sql, finishStatus, orderId);
    }

    @Override
    public int updatePaymentStatus(Integer orderId, String paymentStatus) {
        String sql = "UPDATE `order` SET payment_status = ?, updated_at = NOW() WHERE order_id = ?";
        return jdbcTemplate.update(sql, paymentStatus, orderId);
    }

    @Override
    public int addPayment(Integer orderId, BigDecimal amount) {
        String sql = "UPDATE `order` SET now_money = now_money + ?, updated_at = NOW() " +
                "WHERE order_id = ?";
        return jdbcTemplate.update(sql, amount, orderId);
    }
}