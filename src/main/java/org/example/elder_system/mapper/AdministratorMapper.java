// AdministratorMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Administrator;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdministratorMapper extends BaseMapper<Administrator, Integer> {

    Optional<Administrator> findByUserId(Integer userId);

    List<Administrator> findByRoleLevel(String roleLevel);

    List<Administrator> findAllWithPagination(Integer offset, Integer limit);
    Long countAll();
}