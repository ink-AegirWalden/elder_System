// NormalUserMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.NormalUser;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NormalUserMapper extends BaseMapper<NormalUser, Integer> {

    Optional<NormalUser> findByUserId(Integer userId);

    List<NormalUser> findByFamilyId(Integer familyId);

    List<NormalUser> findByTrueName(String trueName);

    int existsByUserId(Integer userId);
}