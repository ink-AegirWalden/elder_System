package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface NormalUserService {

    CommonDTO getNormalUser(Integer userId);

    PageDTO<org.example.elder_system.entity.NormalUser> getAllNormalUsers(Integer pageNum, Integer pageSize);

    List<org.example.elder_system.entity.NormalUser> getNormalUsersByElderId(Integer elderId);

    CommonDTO createNormalUser(org.example.elder_system.entity.NormalUser normalUser);

    CommonDTO updateNormalUser(Integer userId, org.example.elder_system.entity.NormalUser normalUser);

    CommonDTO deleteNormalUser(Integer userId);
}
