package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.BloodPressure;
import org.example.elder_system.mapper.BloodPressureMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class BloodPressureMapperImpl implements BloodPressureMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public BloodPressureMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(BloodPressure bloodPressure) {
        String sql = "INSERT INTO blood_pressure (elder_id, systolic_pressure, diastolic_pressure, " +
                "heart_rate, measurement_time, measurement_location, device_type, remarks, " +
                "recorded_by, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, bloodPressure.getElderId());
            ps.setBigDecimal(2, bloodPressure.getSystolicPressure());
            ps.setBigDecimal(3, bloodPressure.getDiastolicPressure());

            if (bloodPressure.getHeartRate() != null) {
                ps.setInt(4, bloodPressure.getHeartRate());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setTimestamp(5, java.sql.Timestamp.valueOf(bloodPressure.getMeasurementTime()));

            if (bloodPressure.getMeasurementLocation() != null) {
                ps.setString(6, bloodPressure.getMeasurementLocation());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }

            ps.setString(7, bloodPressure.getDeviceType());
            ps.setString(8, bloodPressure.getRemarks());

            if (bloodPressure.getRecordedBy() != null) {
                ps.setInt(9, bloodPressure.getRecordedBy());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            bloodPressure.setBloodId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer bloodId) {
        String sql = "DELETE FROM blood_pressure WHERE blood_id = ?";
        return jdbcTemplate.update(sql, bloodId);
    }

    @Override
    public int update(BloodPressure bloodPressure) {
        String sql = "UPDATE blood_pressure SET systolic_pressure = ?, diastolic_pressure = ?, " +
                "heart_rate = ?, measurement_time = ?, measurement_location = ?, " +
                "device_type = ?, remarks = ?, recorded_by = ? WHERE blood_id = ?";

        Object[] params = {
                bloodPressure.getSystolicPressure(),
                bloodPressure.getDiastolicPressure(),
                bloodPressure.getHeartRate(),
                bloodPressure.getMeasurementTime(),
                bloodPressure.getMeasurementLocation(),
                bloodPressure.getDeviceType(),
                bloodPressure.getRemarks(),
                bloodPressure.getRecordedBy(),
                bloodPressure.getBloodId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<BloodPressure> findById(Integer bloodId) {
        String sql = "SELECT * FROM blood_pressure WHERE blood_id = ?";
        try {
            BloodPressure bp = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(BloodPressure.class),
                    bloodId
            );
            return Optional.ofNullable(bp);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<BloodPressure> findAll() {
        String sql = "SELECT * FROM blood_pressure ORDER BY measurement_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BloodPressure.class));
    }

    @Override
    public List<BloodPressure> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM blood_pressure WHERE elder_id = ? ORDER BY measurement_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BloodPressure.class), elderId);
    }

    @Override
    public List<BloodPressure> findByElderIdAndTimeRange(Integer elderId, LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM blood_pressure WHERE elder_id = ? " +
                "AND measurement_time >= ? AND measurement_time <= ? " +
                "ORDER BY measurement_time DESC";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(BloodPressure.class),
                elderId,
                java.sql.Timestamp.valueOf(startTime),
                java.sql.Timestamp.valueOf(endTime)
        );
    }

    @Override
    public List<BloodPressure> findByRecordedBy(Integer recordedBy) {
        String sql = "SELECT * FROM blood_pressure WHERE recorded_by = ? ORDER BY measurement_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BloodPressure.class), recordedBy);
    }

    @Override
    public List<BloodPressureStats> getWeeklyAverage(Integer elderId) {
        String sql = "SELECT AVG(systolic_pressure) as avgSystolic, AVG(diastolic_pressure) as avgDiastolic " +
                "FROM blood_pressure WHERE elder_id = ? " +
                "AND measurement_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)";

        return jdbcTemplate.query(sql, rs -> {
            List<BloodPressureStats> stats = new ArrayList<>();
            if (rs.next()) {
                stats.add(new BloodPressureStats() {
                    @Override
                    public Double getAvgSystolic() throws SQLException {
                        return rs.getDouble("avgSystolic");
                    }

                    @Override
                    public Double getAvgDiastolic() throws SQLException {
                        return rs.getDouble("avgDiastolic");
                    }
                });
            }
            return stats;
        }, elderId);
    }
}