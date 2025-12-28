package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Service;
import org.example.elder_system.mapper.ServiceMapper;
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
public class ServiceMapperImpl implements ServiceMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ServiceMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Service service) {
        String sql = "INSERT INTO service (service_name, service_tag, description, base_price, " +
                "min_duration, max_duration, requirements, service_procedure, precautions, " +
                "is_available, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getServiceTag() != null ? service.getServiceTag() : "life");
            ps.setString(3, service.getDescription());
            ps.setBigDecimal(4, service.getBasePrice() != null ? service.getBasePrice() : java.math.BigDecimal.ZERO);
            ps.setBigDecimal(5, service.getMinDuration() != null ? service.getMinDuration() : java.math.BigDecimal.ONE);

            if (service.getMaxDuration() != null) {
                ps.setBigDecimal(6, service.getMaxDuration());
            } else {
                ps.setNull(6, Types.DECIMAL);
            }

            ps.setString(7, service.getRequirements());
            ps.setString(8, service.getServiceProcedure());
            ps.setString(9, service.getPrecautions());
            ps.setBoolean(10, service.getIsAvailable() != null ? service.getIsAvailable() : true);

            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            service.setServiceId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer serviceId) {
        String sql = "DELETE FROM service WHERE service_id = ?";
        return jdbcTemplate.update(sql, serviceId);
    }

    @Override
    public int update(Service service) {
        String sql = "UPDATE service SET service_name = ?, service_tag = ?, " +
                "description = ?, base_price = ?, min_duration = ?, max_duration = ?, " +
                "requirements = ?, service_procedure = ?, precautions = ?, " +
                "is_available = ?, updated_at = NOW() WHERE service_id = ?";

        Object[] params = {
                service.getServiceName(),
                service.getServiceTag(),
                service.getDescription(),
                service.getBasePrice(),
                service.getMinDuration(),
                service.getMaxDuration(),
                service.getRequirements(),
                service.getServiceProcedure(),
                service.getPrecautions(),
                service.getIsAvailable(),
                service.getServiceId()
        };

        return jdbcTemplate.update(sql, params);
    }

    @Override
    public Optional<Service> findById(Integer serviceId) {
        String sql = "SELECT * FROM service WHERE service_id = ?";
        try {
            Service service = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Service.class),
                    serviceId
            );
            return Optional.ofNullable(service);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Service> findByName(String serviceName) {
        String sql = "SELECT * FROM service WHERE service_name = ?";
        try {
            Service service = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Service.class),
                    serviceName
            );
            return Optional.ofNullable(service);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Service> findAll() {
        String sql = "SELECT * FROM service ORDER BY service_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Service.class));
    }

    @Override
    public List<Service> findByTag(String serviceTag) {
        String sql = "SELECT * FROM service WHERE service_tag = ? AND is_available = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Service.class), serviceTag);
    }

    @Override
    public List<Service> findAllAvailable() {
        String sql = "SELECT * FROM service WHERE is_available = true ORDER BY service_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Service.class));
    }

    @Override
    public int deactivate(Integer serviceId) {
        String sql = "UPDATE service SET is_available = false, updated_at = NOW() WHERE service_id = ?";
        return jdbcTemplate.update(sql, serviceId);
    }

    @Override
    public int activate(Integer serviceId) {
        String sql = "UPDATE service SET is_available = true, updated_at = NOW() WHERE service_id = ?";
        return jdbcTemplate.update(sql, serviceId);
    }
}