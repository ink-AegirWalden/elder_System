// ServiceStaffListMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.ServiceStaffList;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceStaffListMapper {

    int insert(ServiceStaffList serviceStaffList);

    ServiceStaffList findByServiceAndStaff(Integer serviceId, Integer staffId);

    List<ServiceStaffList> findByServiceId(Integer serviceId);

    List<ServiceStaffList> findByStaffId(Integer staffId);

    List<ServiceStaffList> findAvailableByServiceId(Integer serviceId);

    int update(ServiceStaffList serviceStaffList);

    int delete(Integer serviceId, Integer staffId);

    int deleteByServiceId(Integer serviceId);

    int deleteByStaffId(Integer staffId);

    int updateAvailabilityStatus(Integer serviceId, Integer staffId, String availabilityStatus);
}