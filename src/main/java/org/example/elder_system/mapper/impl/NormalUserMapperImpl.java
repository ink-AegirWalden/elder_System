// NormalUserMapperImpl.java
package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.NormalUser;
import org.example.elder_system.mapper.NormalUserMapper;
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
public class NormalUserMapperImpl implements NormalUserMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public NormalUserMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(NormalUser normalUser) {
        String sql = "INSERT INTO normal_user (user_id, true_name, family_id, address, call_preference, " +
                "emergency_contact1, emergency_contact2, emergency_contact3, birth_date, gender, " +
                "created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, normalUser.getUserId());
            ps.setString(2, normalUser.getTrueName());

            if (normalUser.getFamilyId() != null) {
                ps.setInt(3, normalUser.getFamilyId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }

            ps.setString(4, normalUser.getAddress());
            ps.setString(5, normalUser.getCallPreference());
            ps.setString(6, normalUser.getEmergencyContact1());
            ps.setString(7, normalUser.getEmergencyContact2());
            ps.setString(8, normalUser.getEmergencyContact3());

            if (normalUser.getBirthDate() != null) {
                ps.setDate(9, java.sql.Date.valueOf(normalUser.getBirthDate()));
            } else {
                ps.setNull(9, Types.DATE);
            }

            ps.setString(10, normalUser.getGender());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            normalUser.setNuserId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer nuserId) {
        String sql = "DELETE FROM normal_user WHERE nuser_id = ?";
        return jdbcTemplate.update(sql, nuserId);
    }

    @Override
    public int update(NormalUser normalUser) {
        String sql = "UPDATE normal_user SET true_name = ?, family_id = ?, address = ?, " +
                "call_preference = ?, emergency_contact1 = ?, emergency_contact2 = ?, " +
                "emergency_contact3 = ?, birth_date = ?, gender = ?, updated_at = NOW() " +
                "WHERE nuser_id = ?";

        Object[] params = {
                normalUser.getTrueName(),
                normalUser.getFamilyId(),
                normalUser.getAddress(),
                normalUser.getCallPreference(),
                normalUser.getEmergencyContact1(),
                normalUser.getEmergencyContact2(),
                normalUser.getEmergencyContact3(),
                normalUser.getBirthDate(),
                normalUser.getGender(),
                normalUser.getNuserId()
        };

        int[] types = {
                Types.VARCHAR,
                Types.INTEGER,
                Types.VARCHAR,
                Types.VARCHAR,
                Types.VARCHAR,
                Types.VARCHAR,
                Types.VARCHAR,
                Types.DATE,
                Types.VARCHAR,
                Types.INTEGER
        };

        return jdbcTemplate.update(sql, params, types);
    }

    @Override
    public Optional<NormalUser> findById(Integer nuserId) {
        String sql = "SELECT * FROM normal_user WHERE nuser_id = ?";
        try {
            NormalUser normalUser = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(NormalUser.class),
                    nuserId
            );
            return Optional.ofNullable(normalUser);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<NormalUser> findAll() {
        String sql = "SELECT * FROM normal_user ORDER BY nuser_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(NormalUser.class));
    }

    @Override
    public Optional<NormalUser> findByUserId(Integer userId) {
        String sql = "SELECT * FROM normal_user WHERE user_id = ?";
        try {
            NormalUser normalUser = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(NormalUser.class),
                    userId
            );
            return Optional.ofNullable(normalUser);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<NormalUser> findByFamilyId(Integer familyId) {
        String sql = "SELECT * FROM normal_user WHERE family_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(NormalUser.class), familyId);
    }

    @Override
    public List<NormalUser> findByTrueName(String trueName) {
        String sql = "SELECT * FROM normal_user WHERE true_name LIKE CONCAT('%', ?, '%')";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(NormalUser.class), trueName);
    }

    @Override
    public int existsByUserId(Integer userId) {
        String sql = "SELECT COUNT(*) FROM normal_user WHERE user_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, userId);
    }
}