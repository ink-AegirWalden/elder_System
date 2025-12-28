// FamilyService.java
package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.FamilyDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface FamilyService {

    /**
     * 添加家庭成员关系
     */
    CommonDTO addFamilyMember(FamilyDTO familyDTO);

    /**
     * 更新家庭成员关系
     */
    CommonDTO updateFamilyMember(Integer familyId, FamilyDTO updateDTO);

    /**
     * 删除家庭成员关系
     */
    CommonDTO deleteFamilyMember(Integer familyId);

    /**
     * 获取老人的家庭成员
     */
    List<FamilyDTO> getElderFamily(Integer elderId);

    /**
     * 获取家属关联的老人
     */
    List<FamilyDTO> getMemberFamily(Integer memberId);

    /**
     * 获取主要联系人
     */
    List<FamilyDTO> getPrimaryContacts(Integer elderId);

    /**
     * 检查是否存在关系
     */
    boolean existsRelationship(Integer elderId, Integer memberId);

    /**
     * 设置主要联系人
     */
    CommonDTO setPrimaryContact(Integer familyId, boolean isPrimary);
}