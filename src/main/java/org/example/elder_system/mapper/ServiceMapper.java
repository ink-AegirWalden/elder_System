// ServiceMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Service;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceMapper extends BaseMapper<Service, Integer> {

    Optional<Service> findByName(String serviceName);

    List<Service> findByTag(String serviceTag);

    List<Service> findAllAvailable();

    int deactivate(Integer serviceId);

    int activate(Integer serviceId);
}