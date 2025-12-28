package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Medication;
import org.example.elder_system.mapper.MedicationMapper;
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
public class MedicationMapperImpl implements MedicationMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public MedicationMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Medication medication) {
        String sql = "INSERT INTO medication (elder_id, medication_name, dosage, frequency, " +
                "administration_route, start_date, end_date, prescribing_doctor, pharmacy, " +
                "remarks, created_at, updated_at, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, medication.getElderId());
            ps.setString(2, medication.getMedicationName());
            ps.setString(3, medication.getDosage());
            ps.setString(4, medication.getFrequency());

            if (medication.getAdministrationRoute() != null) {
                ps.setString(5, medication.getAdministrationRoute());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }

            if (medication.getStartDate() != null) {
                ps.setDate(6, java.sql.Date.valueOf(medication.getStartDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            if (medication.getEndDate() != null) {
                ps.setDate(7, java.sql.Date.valueOf(medication.getEndDate()));
            } else {
                ps.setNull(7, Types.DATE);
            }

            ps.setString(8, medication.getPrescribingDoctor());
            ps.setString(9, medication.getPharmacy());
            ps.setString(10, medication.getRemarks());
            ps.setBoolean(11, medication.getIsActive() != null ? medication.getIsActive() : true);

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            medication.setMedicationId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer medicationId) {
        String sql = "DELETE FROM medication WHERE medication_id = ?";
        return jdbcTemplate.update(sql, medicationId);
    }

    @Override
    public int update(Medication medication) {
        String sql = "UPDATE medication SET medication_name = ?, dosage = ?, frequency = ?, " +
                "administration_route = ?, start_date = ?, end_date = ?, prescribing_doctor = ?, " +
                "pharmacy = ?, remarks = ?, updated_at = NOW(), is_active = ? " +
                "WHERE medication_id = ?";

        Object[] params = {
                medication.getMedicationName(),
                medication.getDosage(),
                medication.getFrequency(),
                medication.getAdministrationRoute(),
                medication.getStartDate(),
                medication.getEndDate(),
                medication.getPrescribingDoctor(),
                medication.getPharmacy(),
                medication.getRemarks(),
                medication.getIsActive(),
                medication.getMedicationId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<Medication> findById(Integer medicationId) {
        String sql = "SELECT * FROM medication WHERE medication_id = ?";
        try {
            Medication medication = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Medication.class),
                    medicationId
            );
            return Optional.ofNullable(medication);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Medication> findAll() {
        String sql = "SELECT * FROM medication ORDER BY medication_id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Medication.class));
    }

    @Override
    public List<Medication> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM medication WHERE elder_id = ? ORDER BY is_active DESC, created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Medication.class), elderId);
    }

    @Override
    public List<Medication> findActiveByElderId(Integer elderId) {
        String sql = "SELECT * FROM medication WHERE elder_id = ? AND is_active = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Medication.class), elderId);
    }

    @Override
    public int deactivate(Integer medicationId) {
        String sql = "UPDATE medication SET is_active = false, updated_at = NOW() WHERE medication_id = ?";
        return jdbcTemplate.update(sql, medicationId);
    }

    @Override
    public int activate(Integer medicationId) {
        String sql = "UPDATE medication SET is_active = true, updated_at = NOW() WHERE medication_id = ?";
        return jdbcTemplate.update(sql, medicationId);
    }
}