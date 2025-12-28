package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Payment;
import org.example.elder_system.mapper.PaymentMapper;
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
public class PaymentMapperImpl implements PaymentMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PaymentMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Payment payment) {
        String sql = "INSERT INTO payment (order_id, amount, payment_method, transaction_no, payer_id, " +
                "payment_status, paid_at, refund_amount, refund_time, payment_channel, remarks, " +
                "created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, payment.getOrderId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod());

            if (payment.getTransactionNo() != null) {
                ps.setString(4, payment.getTransactionNo());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            ps.setInt(5, payment.getPayerId());
            ps.setString(6, payment.getPaymentStatus() != null ? payment.getPaymentStatus() : "pending");

            if (payment.getPaidAt() != null) {
                ps.setTimestamp(7, java.sql.Timestamp.valueOf(payment.getPaidAt()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            ps.setBigDecimal(8, payment.getRefundAmount() != null ? payment.getRefundAmount() : BigDecimal.ZERO);

            if (payment.getRefundTime() != null) {
                ps.setTimestamp(9, java.sql.Timestamp.valueOf(payment.getRefundTime()));
            } else {
                ps.setNull(9, Types.TIMESTAMP);
            }

            ps.setString(10, payment.getPaymentChannel());
            ps.setString(11, payment.getRemarks());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            payment.setPaymentId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer paymentId) {
        String sql = "DELETE FROM payment WHERE payment_id = ?";
        return jdbcTemplate.update(sql, paymentId);
    }

    @Override
    public int update(Payment payment) {
        String sql = "UPDATE payment SET amount = ?, payment_method = ?, " +
                "transaction_no = ?, payer_id = ?, payment_status = ?, " +
                "paid_at = ?, refund_amount = ?, refund_time = ?, " +
                "payment_channel = ?, remarks = ?, updated_at = NOW() " +
                "WHERE payment_id = ?";

        Object[] params = {
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getTransactionNo(),
                payment.getPayerId(),
                payment.getPaymentStatus(),
                payment.getPaidAt(),
                payment.getRefundAmount(),
                payment.getRefundTime(),
                payment.getPaymentChannel(),
                payment.getRemarks(),
                payment.getPaymentId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<Payment> findById(Integer paymentId) {
        String sql = "SELECT * FROM payment WHERE payment_id = ?";
        try {
            Payment payment = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Payment.class),
                    paymentId
            );
            return Optional.ofNullable(payment);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Payment> findAll() {
        String sql = "SELECT * FROM payment ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Payment.class));
    }

    @Override
    public List<Payment> findByOrderId(Integer orderId) {
        String sql = "SELECT * FROM payment WHERE order_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Payment.class), orderId);
    }

    @Override
    public List<Payment> findByPayerId(Integer payerId) {
        String sql = "SELECT * FROM payment WHERE payer_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Payment.class), payerId);
    }

    @Override
    public List<Payment> findByPaymentMethod(String paymentMethod) {
        String sql = "SELECT * FROM payment WHERE payment_method = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Payment.class), paymentMethod);
    }

    @Override
    public List<Payment> findByPaymentStatus(String paymentStatus) {
        String sql = "SELECT * FROM payment WHERE payment_status = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Payment.class), paymentStatus);
    }

    @Override
    public Optional<Payment> findByTransactionNo(String transactionNo) {
        String sql = "SELECT * FROM payment WHERE transaction_no = ?";
        try {
            Payment payment = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Payment.class),
                    transactionNo
            );
            return Optional.ofNullable(payment);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Payment> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM payment WHERE paid_at >= ? AND paid_at <= ? " +
                "ORDER BY paid_at DESC";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(Payment.class),
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public int updatePaymentStatus(Integer paymentId, String paymentStatus, LocalDateTime paidAt) {
        String sql = "UPDATE payment SET payment_status = ?, paid_at = ?, updated_at = NOW() " +
                "WHERE payment_id = ?";
        return jdbcTemplate.update(sql, paymentStatus, java.sql.Timestamp.valueOf(paidAt), paymentId);
    }

    @Override
    public BigDecimal getTotalPaidAmount(Integer orderId) {
        String sql = "SELECT SUM(amount) FROM payment WHERE order_id = ? " +
                "AND payment_status = 'success'";
        BigDecimal result = jdbcTemplate.queryForObject(sql, BigDecimal.class, orderId);
        return result != null ? result : BigDecimal.ZERO;
    }
}