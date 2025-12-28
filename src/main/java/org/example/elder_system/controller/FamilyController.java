package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.FamilyService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.FamilyDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/family")
@RequiredArgsConstructor
public class FamilyController {

    private final FamilyService familyService;

    @PostMapping
    public ResponseEntity<CommonDTO> addFamilyMember(@RequestBody FamilyDTO familyDTO) {
        return ResponseEntity.ok(familyService.addFamilyMember(familyDTO));
    }

    @PutMapping("/{familyId}")
    public ResponseEntity<CommonDTO> updateFamilyMember(@PathVariable Integer familyId,
                                                         @RequestBody FamilyDTO updateDTO) {
        return ResponseEntity.ok(familyService.updateFamilyMember(familyId, updateDTO));
    }

    @DeleteMapping("/{familyId}")
    public ResponseEntity<CommonDTO> deleteFamilyMember(@PathVariable Integer familyId) {
        return ResponseEntity.ok(familyService.deleteFamilyMember(familyId));
    }

    @GetMapping("/elder/{elderId}")
    public ResponseEntity<List<FamilyDTO>> getElderFamily(@PathVariable Integer elderId) {
        return ResponseEntity.ok(familyService.getElderFamily(elderId));
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<FamilyDTO>> getMemberFamily(@PathVariable Integer memberId) {
        return ResponseEntity.ok(familyService.getMemberFamily(memberId));
    }

    @GetMapping("/elder/{elderId}/primary-contacts")
    public ResponseEntity<List<FamilyDTO>> getPrimaryContacts(@PathVariable Integer elderId) {
        return ResponseEntity.ok(familyService.getPrimaryContacts(elderId));
    }

    @GetMapping("/check")
    public ResponseEntity<CommonDTO> existsRelationship(@RequestParam Integer elderId,
                                                         @RequestParam Integer memberId) {
        return ResponseEntity.ok(CommonDTO.success(familyService.existsRelationship(elderId, memberId)));
    }

    @PutMapping("/{familyId}/primary")
    public ResponseEntity<CommonDTO> setPrimaryContact(@PathVariable Integer familyId,
                                                        @RequestParam boolean isPrimary) {
        return ResponseEntity.ok(familyService.setPrimaryContact(familyId, isPrimary));
    }
}
