package org.example.elder_system.mapper;

import java.util.List;
import java.util.Optional;

/**
 * 基础Mapper接口，定义通用的CRUD操作
 * @param <T> 实体类型
 * @param <ID> 主键类型
 */
public interface BaseMapper<T, ID> {

    /**
     * 插入记录
     * @param entity 实体对象
     * @return 插入的行数
     */
    int insert(T entity);

    /**
     * 根据ID删除记录
     * @param id 主键ID
     * @return 删除的行数
     */
    int delete(ID id);

    /**
     * 更新记录
     * @param entity 实体对象
     * @return 更新的行数
     */
    int update(T entity);

    /**
     * 根据ID查询记录
     * @param id 主键ID
     * @return Optional包装的实体对象
     */
    Optional<T> findById(ID id);

    /**
     * 查询所有记录
     * @return 实体列表
     */
    List<T> findAll();
}