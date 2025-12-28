package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Review;
import org.example.elder_system.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReviewMapperImpl implements ReviewMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ReviewMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Review review) {
        String sql = "INSERT INTO review (order_id, submit_id, staff_id, star, description, " +
                "review_tags, is_anonymous, reply_by_staff, reply_time, is_verified, " +
                "created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, review.getOrderId());
            ps.setInt(2, review.getSubmitId());
            ps.setInt(3, review.getStaffId());
            ps.setBigDecimal(4, review.getStar());
            ps.setString(5, review.getDescription());

            // 处理JSON字段
            if (review.getReviewTags() != null && !review.getReviewTags().isEmpty()) {
                // 这里简单处理，实际应该使用JSON序列化
                ps.setString(6, review.getReviewTags().toString());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }

            ps.setBoolean(7, review.getIsAnonymous() != null ? review.getIsAnonymous() : false);
            ps.setString(8, review.getReplyByStaff());

            if (review.getReplyTime() != null) {
                ps.setTimestamp(9, java.sql.Timestamp.valueOf(review.getReplyTime()));
            } else {
                ps.setNull(9, Types.TIMESTAMP);
            }

            ps.setBoolean(10, review.getIsVerified() != null ? review.getIsVerified() : false);

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            review.setReviewId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer reviewId) {
        String sql = "DELETE FROM review WHERE review_id = ?";
        return jdbcTemplate.update(sql, reviewId);
    }

    @Override
    public int update(Review review) {
        String sql = "UPDATE review SET star = ?, description = ?, " +
                "review_tags = ?, is_anonymous = ?, reply_by_staff = ?, " +
                "reply_time = ?, is_verified = ?, updated_at = NOW() " +
                "WHERE review_id = ?";

        Object[] params = {
                review.getStar(),
                review.getDescription(),
                review.getReviewTags() != null ? review.getReviewTags().toString() : null,
                review.getIsAnonymous(),
                review.getReplyByStaff(),
                review.getReplyTime(),
                review.getIsVerified(),
                review.getReviewId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<Review> findById(Integer reviewId) {
        String sql = "SELECT * FROM review WHERE review_id = ?";
        try {
            Review review = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Review.class),
                    reviewId
            );
            return Optional.ofNullable(review);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Review> findByOrderId(Integer orderId) {
        String sql = "SELECT * FROM review WHERE order_id = ?";
        try {
            Review review = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Review.class),
                    orderId
            );
            return Optional.ofNullable(review);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Review> findAll() {
        String sql = "SELECT * FROM review ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class));
    }

    @Override
    public List<Review> findBySubmitId(Integer submitId) {
        String sql = "SELECT * FROM review WHERE submit_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class), submitId);
    }

    @Override
    public List<Review> findByStaffId(Integer staffId) {
        String sql = "SELECT * FROM review WHERE staff_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class), staffId);
    }

    @Override
    public List<Review> findByAnonymousStatus(Boolean isAnonymous) {
        String sql = "SELECT * FROM review WHERE is_anonymous = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class), isAnonymous);
    }

    @Override
    public List<Review> findByVerifiedStatus(Boolean isVerified) {
        String sql = "SELECT * FROM review WHERE is_verified = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class), isVerified);
    }

    @Override
    public ReviewStats getStaffRatingStats(Integer staffId) {
        String sql = "SELECT AVG(star) as avgStar, COUNT(*) as reviewCount FROM review WHERE staff_id = ?";

        return jdbcTemplate.query(sql, rs -> {
            if (rs.next()) {
                return new ReviewStats() {
                    @Override
                    public BigDecimal getAvgStar() throws SQLException {
                        return rs.getBigDecimal("avgStar");
                    }

                    @Override
                    public Integer getReviewCount() throws SQLException {
                        return rs.getInt("reviewCount");
                    }
                };
            }
            return null;
        }, staffId);
    }

    @Override
    public int addReply(Integer reviewId, String replyByStaff) {
        String sql = "UPDATE review SET reply_by_staff = ?, reply_time = NOW(), " +
                "updated_at = NOW() WHERE review_id = ?";
        return jdbcTemplate.update(sql, replyByStaff, reviewId);
    }

    @Override
    public int verifyReview(Integer reviewId) {
        String sql = "UPDATE review SET is_verified = true, updated_at = NOW() WHERE review_id = ?";
        return jdbcTemplate.update(sql, reviewId);
    }
}