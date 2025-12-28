package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;

import java.util.List;


public interface ServiceManageService {

    CommonDTO getService(Integer serviceId);

    PageDTO<org.example.elder_system.entity.Service> getAllServices(Integer pageNum, Integer pageSize);

    List<org.example.elder_system.entity.Service> getServicesByTag(String serviceTag);

    List<org.example.elder_system.entity.Service> getAvailableServices();

    org.example.elder_system.entity.Service getServiceByName(String serviceName);

    CommonDTO createService(org.example.elder_system.entity.Service service);

    CommonDTO updateService(Integer serviceId, org.example.elder_system.entity.Service service);

    CommonDTO deactivateService(Integer serviceId);

    CommonDTO activateService(Integer serviceId);

    CommonDTO deleteService(Integer serviceId);
}
