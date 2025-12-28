package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.Family;
import org.example.elder_system.entity.NormalUser;
import org.example.elder_system.mapper.FamilyMapper;
import org.example.elder_system.mapper.NormalUserMapper;
import org.example.elder_system.service.FamilyService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.FamilyDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FamilyServiceImpl implements FamilyService {

    private final FamilyMapper familyMapper;
    private final NormalUserMapper normalUserMapper;

    @Override
    @Transactional
    public CommonDTO addFamilyMember(FamilyDTO familyDTO) {
        // 参数验证
        if (familyDTO.getElderId() == null || familyDTO.getElderId() <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (familyDTO.getMemberId() == null || familyDTO.getMemberId() <= 0) {
            return CommonDTO.error("家庭成员ID不能为空且必须大于0");
        }

        // 验证老人和家庭成员是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(familyDTO.getElderId());
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        Optional<NormalUser> memberOpt = normalUserMapper.findByUserId(familyDTO.getMemberId());
        if (!memberOpt.isPresent()) {
            return CommonDTO.error(404, "家庭成员用户不存在");
        }

        // 检查是否已经是家庭成员
        Optional<Family> existingRelation = familyMapper.findByElderAndMember(
                familyDTO.getElderId(), familyDTO.getMemberId());
        if (existingRelation.isPresent()) {
            return CommonDTO.error("该用户已是老人的家庭成员");
        }

        // 老人不能是自己的家庭成员
        if (familyDTO.getElderId().equals(familyDTO.getMemberId())) {
            return CommonDTO.error("老人不能添加自己为家庭成员");
        }

        // 关系验证
        if (!StringUtils.hasText(familyDTO.getRelationship())) {
            return CommonDTO.error("亲属关系不能为空");
        }

        // 创建家庭关系记录
        Family family = new Family();
        BeanUtils.copyProperties(familyDTO, family);

        // 设置默认值
        if (family.getCreatedAt() == null) {
            family.setCreatedAt(LocalDateTime.now());
        }

        if (family.getIsPrimary() == null) {
            family.setIsPrimary(false);
        }

        // 如果是设置为主要联系人，需要检查是否已有主要联系人
        if (Boolean.TRUE.equals(family.getIsPrimary())) {
            List<Family> primaryContacts = familyMapper.findPrimaryContactsByElderId(familyDTO.getElderId());
            if (!primaryContacts.isEmpty()) {
                // 可以选择清除其他主要联系人，或者提示用户
                return CommonDTO.error("该老人已存在主要联系人，请先取消现有主要联系人");
            }
        }

        // 保存家庭关系
        int result = familyMapper.insert(family);
        if (result > 0) {
            // 设置返回的ID
            familyDTO.setId(family.getFamilyId());
            return CommonDTO.success("添加家庭成员成功", convertToDTO(family));
        } else {
            return CommonDTO.error("添加家庭成员失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO updateFamilyMember(Integer familyId, FamilyDTO updateDTO) {
        // 参数验证
        if (familyId == null || familyId <= 0) {
            return CommonDTO.error("家庭关系ID不能为空且必须大于0");
        }

        // 验证家庭关系是否存在
        Optional<Family> familyOpt = familyMapper.findById(familyId);
        if (!familyOpt.isPresent()) {
            return CommonDTO.error(404, "家庭关系记录不存在");
        }

        Family family = familyOpt.get();

        // 验证不能修改老人ID和成员ID
        if (updateDTO.getElderId() != null && !updateDTO.getElderId().equals(family.getElderId())) {
            return CommonDTO.error("不能修改老人ID");
        }

        if (updateDTO.getMemberId() != null && !updateDTO.getMemberId().equals(family.getMemberId())) {
            return CommonDTO.error("不能修改家庭成员ID");
        }

        // 更新字段
        if (StringUtils.hasText(updateDTO.getRelationship())) {
            family.setRelationship(updateDTO.getRelationship());
        }


        // 更新主要联系人状态
        if (updateDTO.getIsPrimary() != null) {
            // 如果设置为非主要联系人，直接更新
            if (!updateDTO.getIsPrimary()) {
                family.setIsPrimary(false);
            } else {
                // 如果设置为主要联系人，需要检查是否已有其他主要联系人
                List<Family> primaryContacts = familyMapper.findPrimaryContactsByElderId(family.getElderId());
                if (!primaryContacts.isEmpty()) {
                    // 清除其他主要联系人
                    for (Family primaryContact : primaryContacts) {
                        if (!primaryContact.getFamilyId().equals(familyId)) {
                            primaryContact.setIsPrimary(false);
                            familyMapper.update(primaryContact);
                        }
                    }
                }
                family.setIsPrimary(true);
            }
        }

        // 执行更新
        int result = familyMapper.update(family);
        if (result > 0) {
            return CommonDTO.success("更新家庭成员信息成功", convertToDTO(family));
        } else {
            return CommonDTO.error("更新家庭成员信息失败");
        }
    }

    @Override
    @Transactional
    public CommonDTO deleteFamilyMember(Integer familyId) {
        // 参数验证
        if (familyId == null || familyId <= 0) {
            return CommonDTO.error("家庭关系ID不能为空且必须大于0");
        }

        // 验证家庭关系是否存在
        Optional<Family> familyOpt = familyMapper.findById(familyId);
        if (!familyOpt.isPresent()) {
            return CommonDTO.error(404, "家庭关系记录不存在");
        }

        Family family = familyOpt.get();

        // 检查是否是主要联系人
        boolean isPrimary = Boolean.TRUE.equals(family.getIsPrimary());

        // 删除家庭关系
        int result = familyMapper.delete(familyId);
        if (result > 0) {
            String message = isPrimary ?
                    "主要联系人删除成功，请及时设置新的主要联系人" :
                    "家庭成员删除成功";
            return CommonDTO.success(message, null);
        } else {
            return CommonDTO.error("删除家庭成员失败");
        }
    }

    @Override
    public List<FamilyDTO> getElderFamily(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return List.of();
        }

        List<Family> familyList = familyMapper.findByElderId(elderId);
        return familyList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FamilyDTO> getMemberFamily(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return List.of();
        }

        List<Family> familyList = familyMapper.findByMemberId(memberId);
        return familyList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FamilyDTO> getPrimaryContacts(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return List.of();
        }

        List<Family> primaryContacts = familyMapper.findPrimaryContactsByElderId(elderId);
        return primaryContacts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsRelationship(Integer elderId, Integer memberId) {
        if (elderId == null || elderId <= 0 || memberId == null || memberId <= 0) {
            return false;
        }

        Optional<Family> familyOpt = familyMapper.findByElderAndMember(elderId, memberId);
        return familyOpt.isPresent();
    }

    @Override
    @Transactional
    public CommonDTO setPrimaryContact(Integer familyId, boolean isPrimary) {
        // 参数验证
        if (familyId == null || familyId <= 0) {
            return CommonDTO.error("家庭关系ID不能为空且必须大于0");
        }

        // 验证家庭关系是否存在
        Optional<Family> familyOpt = familyMapper.findById(familyId);
        if (!familyOpt.isPresent()) {
            return CommonDTO.error(404, "家庭关系记录不存在");
        }

        Family family = familyOpt.get();

        if (isPrimary) {
            // 设置为主要联系人
            List<Family> existingPrimaryContacts = familyMapper.findPrimaryContactsByElderId(family.getElderId());

            // 清除其他主要联系人
            for (Family existingContact : existingPrimaryContacts) {
                if (!existingContact.getFamilyId().equals(familyId)) {
                    existingContact.setIsPrimary(false);
                    familyMapper.update(existingContact);
                }
            }

            family.setIsPrimary(true);
            familyMapper.update(family);

            // 获取家庭成员信息
            Optional<NormalUser> memberOpt = normalUserMapper.findByUserId(family.getMemberId());
            String memberName = memberOpt.map(NormalUser::getTrueName).orElse("未知");

            return CommonDTO.success(
                    String.format("已将%s设置为主要联系人", memberName),
                    convertToDTO(family)
            );

        } else {
            // 取消主要联系人
            if (Boolean.FALSE.equals(family.getIsPrimary())) {
                return CommonDTO.error("该联系人当前不是主要联系人");
            }

            family.setIsPrimary(false);
            familyMapper.update(family);

            return CommonDTO.success("已取消主要联系人", convertToDTO(family));
        }
    }

    /**
     * 将Family实体转换为FamilyDTO
     */
    private FamilyDTO convertToDTO(Family family) {
        FamilyDTO dto = new FamilyDTO();
        BeanUtils.copyProperties(family, dto);

        // 获取家庭成员的真实姓名
        if (family.getMemberId() != null) {
            Optional<NormalUser> memberOpt = normalUserMapper.findByUserId(family.getMemberId());
            memberOpt.ifPresent(member -> dto.setTrueName(member.getTrueName()));
        }

        return dto;
    }

    // 可选：添加一些辅助方法

    /**
     * 获取老人的家庭成员数量
     */
    public CommonDTO getFamilyMemberCount(Integer elderId) {
        if (elderId == null || elderId <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        int count = familyMapper.countByElderId(elderId);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("elderId", elderId);
        result.put("familyMemberCount", count);

        return CommonDTO.success("获取家庭成员数量成功", result);
    }

    /**
     * 批量导入家庭成员
     */
    @Transactional
    public CommonDTO batchAddFamilyMembers(Integer elderId, List<FamilyDTO> familyDTOList) {
        if (elderId == null || elderId <= 0) {
            return CommonDTO.error("老人ID不能为空且必须大于0");
        }

        if (familyDTOList == null || familyDTOList.isEmpty()) {
            return CommonDTO.error("家庭成员列表不能为空");
        }

        // 验证老人是否存在
        Optional<NormalUser> elderOpt = normalUserMapper.findByUserId(elderId);
        if (!elderOpt.isPresent()) {
            return CommonDTO.error(404, "老人用户不存在");
        }

        List<FamilyDTO> successList = new java.util.ArrayList<>();
        List<FamilyDTO> failedList = new java.util.ArrayList<>();

        for (FamilyDTO familyDTO : familyDTOList) {
            familyDTO.setElderId(elderId);

            // 验证必要字段
            if (familyDTO.getMemberId() == null || familyDTO.getMemberId() <= 0) {
                familyDTO.setNotes("家庭成员ID无效");
                failedList.add(familyDTO);
                continue;
            }

            if (!StringUtils.hasText(familyDTO.getRelationship())) {
                familyDTO.setNotes("亲属关系不能为空");
                failedList.add(familyDTO);
                continue;
            }

            // 验证家庭成员是否存在
            Optional<NormalUser> memberOpt = normalUserMapper.findByUserId(familyDTO.getMemberId());
            if (!memberOpt.isPresent()) {
                familyDTO.setNotes("家庭成员用户不存在");
                failedList.add(familyDTO);
                continue;
            }

            // 检查是否已存在关系
            Optional<Family> existing = familyMapper.findByElderAndMember(elderId, familyDTO.getMemberId());
            if (existing.isPresent()) {
                familyDTO.setNotes("该家庭成员已存在");
                failedList.add(familyDTO);
                continue;
            }

            // 添加家庭成员
            CommonDTO result = addFamilyMember(familyDTO);
            if (result.getCode() == 200) {
                successList.add(familyDTO);
            } else {
                familyDTO.setNotes(result.getMessage());
                failedList.add(familyDTO);
            }
        }

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("elderId", elderId);
        result.put("total", familyDTOList.size());
        result.put("successCount", successList.size());
        result.put("failedCount", failedList.size());
        result.put("successList", successList);
        result.put("failedList", failedList);

        String message = String.format("批量导入完成，成功：%d，失败：%d",
                successList.size(), failedList.size());

        return CommonDTO.success(message, result);
    }
}