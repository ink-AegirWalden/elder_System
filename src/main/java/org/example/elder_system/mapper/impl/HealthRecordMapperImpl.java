package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.HealthRecord;
import org.example.elder_system.mapper.HealthRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class HealthRecordMapperImpl implements HealthRecordMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public HealthRecordMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(HealthRecord healthRecord) {
        String sql = "INSERT INTO health_record (elder_id, height, weight, blood_type, allergies, " +
                "special_needs, chronic_diseases, recent_surgery, disability_level, vision_status, " +
                "hearing_status, mobility_status, last_checkup_date, next_checkup_date, " +
                "primary_doctor, hospital, emergency_instructions, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, healthRecord.getElderId());

            setNullableBigDecimal(ps, 2, healthRecord.getHeight());
            setNullableBigDecimal(ps, 3, healthRecord.getWeight());
            setNullableString(ps, 4, healthRecord.getBloodType());
            setNullableString(ps, 5, healthRecord.getAllergies());
            setNullableString(ps, 6, healthRecord.getSpecialNeeds());
            setNullableString(ps, 7, healthRecord.getChronicDiseases());
            setNullableString(ps, 8, healthRecord.getRecentSurgery());
            setNullableString(ps, 9, healthRecord.getDisabilityLevel());
            setNullableString(ps, 10, healthRecord.getVisionStatus());
            setNullableString(ps, 11, healthRecord.getHearingStatus());
            setNullableString(ps, 12, healthRecord.getMobilityStatus());
            setNullableDate(ps, 13, healthRecord.getLastCheckupDate());
            setNullableDate(ps, 14, healthRecord.getNextCheckupDate());
            setNullableString(ps, 15, healthRecord.getPrimaryDoctor());
            setNullableString(ps, 16, healthRecord.getHospital());
            setNullableString(ps, 17, healthRecord.getEmergencyInstructions());

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            healthRecord.setHealthId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer healthId) {
        String sql = "DELETE FROM health_record WHERE health_id = ?";
        return jdbcTemplate.update(sql, healthId);
    }

    @Override
    public int update(HealthRecord healthRecord) {
        StringBuilder sql = new StringBuilder("UPDATE health_record SET ");
        List<Object> params = new ArrayList<>();

        sql.append("height = ?, ");
        params.add(healthRecord.getHeight());

        sql.append("weight = ?, ");
        params.add(healthRecord.getWeight());

        sql.append("blood_type = ?, ");
        params.add(healthRecord.getBloodType());

        sql.append("allergies = ?, ");
        params.add(healthRecord.getAllergies());

        sql.append("special_needs = ?, ");
        params.add(healthRecord.getSpecialNeeds());

        sql.append("chronic_diseases = ?, ");
        params.add(healthRecord.getChronicDiseases());

        sql.append("recent_surgery = ?, ");
        params.add(healthRecord.getRecentSurgery());

        sql.append("disability_level = ?, ");
        params.add(healthRecord.getDisabilityLevel());

        sql.append("vision_status = ?, ");
        params.add(healthRecord.getVisionStatus());

        sql.append("hearing_status = ?, ");
        params.add(healthRecord.getHearingStatus());

        sql.append("mobility_status = ?, ");
        params.add(healthRecord.getMobilityStatus());

        sql.append("last_checkup_date = ?, ");
        params.add(healthRecord.getLastCheckupDate());

        sql.append("next_checkup_date = ?, ");
        params.add(healthRecord.getNextCheckupDate());

        sql.append("primary_doctor = ?, ");
        params.add(healthRecord.getPrimaryDoctor());

        sql.append("hospital = ?, ");
        params.add(healthRecord.getHospital());

        sql.append("emergency_instructions = ?, ");
        params.add(healthRecord.getEmergencyInstructions());

        sql.append("updated_at = NOW() WHERE health_id = ?");
        params.add(healthRecord.getHealthId());

        return jdbcTemplate.update(sql.toString(), params.toArray());
    }

    @Override
    public Optional<HealthRecord> findById(Integer healthId) {
        String sql = "SELECT * FROM health_record WHERE health_id = ?";
        try {
            HealthRecord hr = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(HealthRecord.class),
                    healthId
            );
            return Optional.ofNullable(hr);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<HealthRecord> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM health_record WHERE elder_id = ?";
        try {
            HealthRecord hr = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(HealthRecord.class),
                    elderId
            );
            return Optional.ofNullable(hr);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<HealthRecord> findAll() {
        String sql = "SELECT * FROM health_record ORDER BY health_id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(HealthRecord.class));
    }

    @Override
    public boolean existsByElderId(Integer elderId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM health_record WHERE elder_id = ?)";
        return jdbcTemplate.queryForObject(sql, Boolean.class, elderId);
    }

    // 辅助方法
    private void setNullableBigDecimal(PreparedStatement ps, int index, java.math.BigDecimal value) throws java.sql.SQLException {
        if (value != null) {
            ps.setBigDecimal(index, value);
        } else {
            ps.setNull(index, Types.DECIMAL);
        }
    }

    private void setNullableString(PreparedStatement ps, int index, String value) throws java.sql.SQLException {
        if (value != null && !value.isEmpty()) {
            ps.setString(index, value);
        } else {
            ps.setNull(index, Types.VARCHAR);
        }
    }

    private void setNullableDate(PreparedStatement ps, int index, java.time.LocalDate value) throws java.sql.SQLException {
        if (value != null) {
            ps.setDate(index, java.sql.Date.valueOf(value));
        } else {
            ps.setNull(index, Types.DATE);
        }
    }
}