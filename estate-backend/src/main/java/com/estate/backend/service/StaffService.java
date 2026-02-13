package com.estate.backend.service;

import com.estate.backend.model.Skill;
import com.estate.backend.model.StaffProfile;
import com.estate.backend.model.User;
import com.estate.backend.repository.StaffProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffProfileRepository staffProfileRepository;

    public StaffProfile createStaffProfile(StaffProfile profile) {
        return staffProfileRepository.save(profile);
    }

    public Optional<StaffProfile> getProfileByUser(User user) {
        return staffProfileRepository.findByUserId(user.getId()); // Assuming proper mapping
    }

    public List<StaffProfile> findAvailableStaffBySkill(Skill skill) {
        return staffProfileRepository.findBySkillsContainingAndIsAvailableTrue(skill);
    }

    public void updateAvailability(String staffId, boolean isAvailable) {
        staffProfileRepository.findById(staffId).ifPresent(profile -> {
            profile.setAvailable(isAvailable);
            staffProfileRepository.save(profile);
        });
    }
}
