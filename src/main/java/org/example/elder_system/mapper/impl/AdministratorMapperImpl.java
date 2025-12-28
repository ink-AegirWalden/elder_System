package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Administrator;
import org.example.elder_system.mapper.AdministratorMapper;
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
public class AdministratorMapperImpl implements AdministratorMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public AdministratorMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Administrator administrator) {
        String sql = "INSERT INTO administrator (user_id, department, role_level, created_at) " +
                "VALUES (?, ?, ?, NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, administrator.getUserId());

            if (administrator.getDepartment() != null) {
                ps.setString(2, administrator.getDepartment());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }

            ps.setString(3, administrator.getRoleLevel() != null ? administrator.getRoleLevel() : "normal");

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            administrator.setAdministratorId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer administratorId) {
        String sql = "DELETE FROM administrator WHERE administrator_id = ?";
        return jdbcTemplate.update(sql, administratorId);
    }

    @Override
    public int update(Administrator administrator) {
        String sql = "UPDATE administrator SET department = ?, role_level = ? " +
                "WHERE administrator_id = ?";
        return jdbcTemplate.update(sql,
                administrator.getDepartment(),
                administrator.getRoleLevel(),
                administrator.getAdministratorId()
        );
    }

    @Override
    public Optional<Administrator> findById(Integer administratorId) {
        String sql = "SELECT * FROM administrator WHERE administrator_id = ?";
        try {
            Administrator admin = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Administrator.class),
                    administratorId
            );
            return Optional.ofNullable(admin);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Administrator> findAll() {
        String sql = "SELECT * FROM administrator ORDER BY administrator_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Administrator.class));
    }

    @Override
    public Optional<Administrator> findByUserId(Integer userId) {
        String sql = "SELECT * FROM administrator WHERE user_id = ?";
        try {
            Administrator admin = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Administrator.class),
                    userId
            );
            return Optional.ofNullable(admin);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Administrator> findByRoleLevel(String roleLevel) {
        String sql = "SELECT * FROM administrator WHERE role_level = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Administrator.class), roleLevel);
    }

    @Override
    public List<Administrator> findAllWithPagination(Integer offset, Integer limit) {
        String sql = "SELECT * FROM administrator ORDER BY administrator_id LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(Administrator.class),
                limit, offset);

    }

    @Override
    public Long countAll() {
        String sql = "SELECT COUNT(*) FROM administrator";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
}