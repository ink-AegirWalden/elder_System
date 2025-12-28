// UserMapper.java
package org.example.elder_system.mapper;

import org.example.elder_system.entity.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserMapper extends BaseMapper<User, Integer> {

    // 扩展的特定查询方法
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findByUserType(String userType);

    int existsByUsername(String username);

    int existsByEmail(String email);

    int updatePassword(Integer userId, String password);

    int deleteLogic(Integer userId);

    List<User> findAllActive();
}