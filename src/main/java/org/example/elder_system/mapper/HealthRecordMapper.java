// HealthRecordMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.HealthRecord;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HealthRecordMapper extends BaseMapper<HealthRecord, Integer> {

    Optional<HealthRecord> findByElderId(Integer elderId);

    boolean existsByElderId(Integer elderId);
}