// StaffMapperImpl.java
package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Staff;
import org.example.elder_system.mapper.StaffMapper;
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
import java.util.List;
import java.util.Optional;

@Repository
public class StaffMapperImpl implements StaffMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public StaffMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Staff staff) {
        String sql = "INSERT INTO staff (user_id, full_name, id_card, status, rating, rating_count, " +
                "credential_picture, specialties, experience_years, hourly_rate, is_certified, " +
                "certification_date, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, staff.getUserId());
            ps.setString(2, staff.getFullName());

            if (staff.getIdCard() != null) {
                ps.setString(3, staff.getIdCard());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }

            ps.setString(4, staff.getStatus() != null ? staff.getStatus() : "free");
            ps.setBigDecimal(5, staff.getRating() != null ? staff.getRating() : BigDecimal.ZERO);
            ps.setInt(6, staff.getRatingCount() != null ? staff.getRatingCount() : 0);
            ps.setString(7, staff.getCredentialPicture());
            ps.setString(8, staff.getSpecialties());
            ps.setInt(9, staff.getExperienceYears() != null ? staff.getExperienceYears() : 0);
            ps.setBigDecimal(10, staff.getHourlyRate());
            ps.setBoolean(11, staff.getIsCertified() != null ? staff.getIsCertified() : false);

            if (staff.getCertificationDate() != null) {
                ps.setDate(12, java.sql.Date.valueOf(staff.getCertificationDate()));
            } else {
                ps.setNull(12, Types.DATE);
            }

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            staff.setStaffId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer staffId) {
        String sql = "DELETE FROM staff WHERE staff_id = ?";
        return jdbcTemplate.update(sql, staffId);
    }

    @Override
    public int update(Staff staff) {
        String sql = "UPDATE staff SET full_name = ?, id_card = ?, status = ?, " +
                "rating = ?, rating_count = ?, credential_picture = ?, specialties = ?, " +
                "experience_years = ?, hourly_rate = ?, is_certified = ?, certification_date = ?, " +
                "updated_at = NOW() WHERE staff_id = ?";

        Object[] params = {
                staff.getFullName(),
                staff.getIdCard(),
                staff.getStatus(),
                staff.getRating(),
                staff.getRatingCount(),
                staff.getCredentialPicture(),
                staff.getSpecialties(),
                staff.getExperienceYears(),
                staff.getHourlyRate(),
                staff.getIsCertified(),
                staff.getCertificationDate(),
                staff.getStaffId()
        };

        int[] types = {
                Types.VARCHAR,
                Types.VARCHAR,
                Types.VARCHAR,
                Types.DECIMAL,
                Types.INTEGER,
                Types.VARCHAR,
                Types.VARCHAR,
                Types.INTEGER,
                Types.DECIMAL,
                Types.BOOLEAN,
                Types.DATE,
                Types.INTEGER
        };

        return jdbcTemplate.update(sql, params, types);
    }

    @Override
    public Optional<Staff> findById(Integer staffId) {
        String sql = "SELECT * FROM staff WHERE staff_id = ?";
        try {
            Staff staff = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Staff.class),
                    staffId
            );
            return Optional.ofNullable(staff);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Staff> findAll() {
        String sql = "SELECT * FROM staff ORDER BY staff_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Staff.class));
    }

    @Override
    public Optional<Staff> findByUserId(Integer userId) {
        String sql = "SELECT * FROM staff WHERE user_id = ?";
        try {
            Staff staff = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Staff.class),
                    userId
            );
            return Optional.ofNullable(staff);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Staff> findByIdCard(String idCard) {
        String sql = "SELECT * FROM staff WHERE id_card = ?";
        try {
            Staff staff = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Staff.class),
                    idCard
            );
            return Optional.ofNullable(staff);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Staff> findByStatus(String status) {
        String sql = "SELECT * FROM staff WHERE status = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Staff.class), status);
    }

    @Override
    public List<Staff> findCertifiedStaff() {
        String sql = "SELECT * FROM staff WHERE is_certified = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Staff.class));
    }

    @Override
    public List<Staff> findAllOrderByRating() {
        String sql = "SELECT * FROM staff ORDER BY rating DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Staff.class));
    }

    @Override
    public int updateStatus(Integer staffId, String status) {
        String sql = "UPDATE staff SET status = ?, updated_at = NOW() WHERE staff_id = ?";
        return jdbcTemplate.update(sql, status, staffId);
    }

    @Override
    public int updateRating(Integer staffId, BigDecimal rating, Integer ratingCount) {
        String sql = "UPDATE staff SET rating = ?, rating_count = ?, updated_at = NOW() " +
                "WHERE staff_id = ?";
        return jdbcTemplate.update(sql, rating, ratingCount, staffId);
    }
}