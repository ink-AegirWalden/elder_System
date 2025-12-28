// UserMapperImpl.java
package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.User;
import org.example.elder_system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class UserMapperImpl implements UserMapper {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public UserMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
    }

    @Override
    public int insert(User user) {
        String sql = "INSERT INTO user (username, password, email, phone, user_type, created_at, updated_at, is_active) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), NOW(), ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getUserType());
            ps.setBoolean(6, user.getIsActive() != null ? user.getIsActive() : true);
            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            user.setUserId(keyHolder.getKey().intValue());
        }
        return result;
    }


    @Override
    public int delete(Integer userId) {
        String sql = "DELETE FROM user WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId);
    }

    @Override
    public int update(User user) {
        String sql = "UPDATE user SET username = ?, email = ?, phone = ?, " +
                "user_type = ?, updated_at = NOW(), is_active = ? " +
                "WHERE user_id = ?";
        return jdbcTemplate.update(sql,
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getUserType(),
                user.getIsActive(),
                user.getUserId()
        );
    }

    @Override
    public Optional<User> findById(Integer userId) {
        String sql = "SELECT * FROM user WHERE user_id = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(User.class),
                    userId
            );
            return Optional.ofNullable(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM user";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(User.class),
                    username
            );
            return Optional.ofNullable(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM user WHERE email = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(User.class),
                    email
            );
            return Optional.ofNullable(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> findByUserType(String userType) {
        String sql = "SELECT * FROM user WHERE user_type = ? AND is_active = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class), userType);
    }

    @Override
    public int existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, username);
    }

    @Override
    public int existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM user WHERE email = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, email);
    }

    @Override
    public int updatePassword(Integer userId, String password) {
        String sql = "UPDATE user SET password = ?, updated_at = NOW() WHERE user_id = ?";
        return jdbcTemplate.update(sql, password, userId);
    }

    @Override
    public int deleteLogic(Integer userId) {
        String sql = "UPDATE user SET is_active = false WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId);
    }

    @Override
    public List<User> findAllActive() {
        String sql = "SELECT * FROM user WHERE is_active = true ORDER BY user_id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class));
    }
}