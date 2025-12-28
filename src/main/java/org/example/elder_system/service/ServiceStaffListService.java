package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ServiceStaffListService {

    CommonDTO addServiceStaff(org.example.elder_system.entity.ServiceStaffList serviceStaffList);

    CommonDTO updateServiceStaff(org.example.elder_system.entity.ServiceStaffList serviceStaffList);

    CommonDTO deleteServiceStaff(Integer serviceId, Integer staffId);

    org.example.elder_system.entity.ServiceStaffList getServiceStaff(Integer serviceId, Integer staffId);

    List<org.example.elder_system.entity.ServiceStaffList> getStaffByServiceId(Integer serviceId);

    List<org.example.elder_system.entity.ServiceStaffList> getServicesByStaffId(Integer staffId);

    List<org.example.elder_system.entity.ServiceStaffList> getAvailableStaffByServiceId(Integer serviceId);

    CommonDTO updateAvailabilityStatus(Integer serviceId, Integer staffId, String availabilityStatus);

    CommonDTO deleteByServiceId(Integer serviceId);

    CommonDTO deleteByStaffId(Integer staffId);
}
