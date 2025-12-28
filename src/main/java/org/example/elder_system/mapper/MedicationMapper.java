// MedicationMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Medication;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicationMapper extends BaseMapper<Medication, Integer> {

    List<Medication> findByElderId(Integer elderId);

    List<Medication> findActiveByElderId(Integer elderId);

    int deactivate(Integer medicationId);

    int activate(Integer medicationId);
}