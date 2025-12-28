// FamilyMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Family;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FamilyMapper extends BaseMapper<Family, Integer> {

    Optional<Family> findByElderAndMember(Integer elderId, Integer memberId);

    List<Family> findByElderId(Integer elderId);

    List<Family> findByMemberId(Integer memberId);

    List<Family> findPrimaryContactsByElderId(Integer elderId);

    int countByElderId(Integer elderId);
}