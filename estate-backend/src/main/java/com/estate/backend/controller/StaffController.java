package com.estate.backend.controller;

import com.estate.backend.model.Skill;
import com.estate.backend.model.StaffProfile;
import com.estate.backend.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    public StaffProfile createProfile(@RequestBody StaffProfile profile) {
        return staffService.createStaffProfile(profile);
    }

    @GetMapping("/skills/{skill}")
    public List<StaffProfile> getAvailableStaffBySkill(@PathVariable Skill skill) {
        return staffService.findAvailableStaffBySkill(skill);
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<Void> updateAvailability(@PathVariable String id, @RequestParam boolean available) {
        staffService.updateAvailability(id, available);
        return ResponseEntity.ok().build();
    }
}
