package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Notification;
import org.example.elder_system.mapper.NotificationMapper;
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
public class NotificationMapperImpl implements NotificationMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public NotificationMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Notification notification) {
        String sql = "INSERT INTO notification (user_id, title, content, notification_type, " +
                "related_id, related_type, is_read, read_time, priority, expire_time, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getTitle());
            ps.setString(3, notification.getContent());
            ps.setString(4, notification.getNotificationType());

            if (notification.getRelatedId() != null) {
                ps.setInt(5, notification.getRelatedId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            if (notification.getRelatedType() != null) {
                ps.setString(6, notification.getRelatedType());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }

            ps.setBoolean(7, notification.getIsRead() != null ? notification.getIsRead() : false);

            if (notification.getReadTime() != null) {
                ps.setTimestamp(8, java.sql.Timestamp.valueOf(notification.getReadTime()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }

            ps.setString(9, notification.getPriority() != null ? notification.getPriority() : "medium");

            if (notification.getExpireTime() != null) {
                ps.setTimestamp(10, java.sql.Timestamp.valueOf(notification.getExpireTime()));
            } else {
                ps.setNull(10, Types.TIMESTAMP);
            }

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            notification.setNotificationId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer notificationId) {
        String sql = "DELETE FROM notification WHERE notification_id = ?";
        return jdbcTemplate.update(sql, notificationId);
    }

    @Override
    public int update(Notification notification) {
        String sql = "UPDATE notification SET title = ?, content = ?, " +
                "notification_type = ?, related_id = ?, related_type = ?, " +
                "is_read = ?, read_time = ?, priority = ?, expire_time = ? " +
                "WHERE notification_id = ?";

        Object[] params = {
                notification.getTitle(),
                notification.getContent(),
                notification.getNotificationType(),
                notification.getRelatedId(),
                notification.getRelatedType(),
                notification.getIsRead(),
                notification.getReadTime(),
                notification.getPriority(),
                notification.getExpireTime(),
                notification.getNotificationId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<Notification> findById(Integer notificationId) {
        String sql = "SELECT * FROM notification WHERE notification_id = ?";
        try {
            Notification notification = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Notification.class),
                    notificationId
            );
            return Optional.ofNullable(notification);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Notification> findAll() {
        String sql = "SELECT * FROM notification ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class));
    }

    @Override
    public List<Notification> findByUserId(Integer userId) {
        String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class), userId);
    }

    @Override
    public List<Notification> findByNotificationType(String notificationType) {
        String sql = "SELECT * FROM notification WHERE notification_type = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class), notificationType);
    }

    @Override
    public List<Notification> findByReadStatus(Boolean isRead) {
        String sql = "SELECT * FROM notification WHERE is_read = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class), isRead);
    }

    @Override
    public List<Notification> findUnreadByUserId(Integer userId) {
        String sql = "SELECT * FROM notification WHERE user_id = ? AND is_read = false " +
                "ORDER BY priority DESC, created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class), userId);
    }

    @Override
    public List<Notification> findExpiredNotifications() {
        String sql = "SELECT * FROM notification WHERE expire_time IS NOT NULL " +
                "AND expire_time < NOW() AND is_read = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Notification.class));
    }

    @Override
    public int markAsRead(Integer notificationId) {
        String sql = "UPDATE notification SET is_read = true, read_time = NOW() " +
                "WHERE notification_id = ?";
        return jdbcTemplate.update(sql, notificationId);
    }

    @Override
    public int markAllAsRead(Integer userId) {
        String sql = "UPDATE notification SET is_read = true, read_time = NOW() " +
                "WHERE user_id = ? AND is_read = false";
        return jdbcTemplate.update(sql, userId);
    }

    @Override
    public int deleteExpiredNotifications() {
        String sql = "DELETE FROM notification WHERE expire_time IS NOT NULL " +
                "AND expire_time < NOW() AND is_read = true";
        return jdbcTemplate.update(sql);
    }
}