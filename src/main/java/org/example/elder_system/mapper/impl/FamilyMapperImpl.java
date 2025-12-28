// FamilyMapperImpl.java
package org.example.elder_system.mapper.impl;


import org.example.elder_system.entity.Family;
import org.example.elder_system.mapper.FamilyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class FamilyMapperImpl implements FamilyMapper {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public FamilyMapperImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int insert(Family family) {
        String sql = "INSERT INTO family (elder_id, member_id, relationship, is_primary, " +
                "can_manage_health, can_request_service, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, family.getElderId());
            ps.setInt(2, family.getMemberId());
            ps.setString(3, family.getRelationship());
            ps.setBoolean(4, family.getIsPrimary() != null ? family.getIsPrimary() : false);
            ps.setBoolean(5, family.getCanManageHealth() != null ? family.getCanManageHealth() : false);
            ps.setBoolean(6, family.getCanRequestService() != null ? family.getCanRequestService() : true);
            return ps;
        }, keyHolder);

        if (result > 0 && keyHolder.getKey() != null) {
            family.setFamilyId(keyHolder.getKey().intValue());
        }
        return result;
    }

    @Override
    public int delete(Integer familyId) {
        String sql = "DELETE FROM family WHERE family_id = ?";
        return jdbcTemplate.update(sql, familyId);
    }

    @Override
    public int update(Family family) {
        String sql = "UPDATE family SET relationship = ?, is_primary = ?, " +
                "can_manage_health = ?, can_request_service = ?, updated_at = NOW() " +
                "WHERE family_id = ?";
        return jdbcTemplate.update(sql,
                family.getRelationship(),
                family.getIsPrimary(),
                family.getCanManageHealth(),
                family.getCanRequestService(),
                family.getFamilyId()
        );
    }

    @Override
    public Optional<Family> findById(Integer familyId) {
        String sql = "SELECT * FROM family WHERE family_id = ?";
        try {
            Family family = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Family.class),
                    familyId
            );
            return Optional.ofNullable(family);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Family> findAll() {
        String sql = "SELECT * FROM family ORDER BY family_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Family.class));
    }

    @Override
    public Optional<Family> findByElderAndMember(Integer elderId, Integer memberId) {
        String sql = "SELECT * FROM family WHERE elder_id = ? AND member_id = ?";
        try {
            Family family = jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(Family.class),
                    elderId, memberId
            );
            return Optional.ofNullable(family);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Family> findByElderId(Integer elderId) {
        String sql = "SELECT * FROM family WHERE elder_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Family.class), elderId);
    }

    @Override
    public List<Family> findByMemberId(Integer memberId) {
        String sql = "SELECT * FROM family WHERE member_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Family.class), memberId);
    }

    @Override
    public List<Family> findPrimaryContactsByElderId(Integer elderId) {
        String sql = "SELECT * FROM family WHERE is_primary = true AND elder_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Family.class), elderId);
    }

    @Override
    public int countByElderId(Integer elderId) {
        String sql = "SELECT COUNT(*) FROM family WHERE elder_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, elderId);
    }
}