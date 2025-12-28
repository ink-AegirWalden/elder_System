// StaffMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Staff;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffMapper extends BaseMapper<Staff, Integer> {

    Optional<Staff> findByUserId(Integer userId);

    Optional<Staff> findByIdCard(String idCard);

    List<Staff> findByStatus(String status);

    List<Staff> findCertifiedStaff();

    List<Staff> findAllOrderByRating();

    int updateStatus(Integer staffId, String status);

    int updateRating(Integer staffId, BigDecimal rating, Integer ratingCount);
}