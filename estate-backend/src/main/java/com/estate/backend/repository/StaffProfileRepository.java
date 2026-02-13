package com.estate.backend.repository;

import com.estate.backend.model.Skill;
import com.estate.backend.model.StaffProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffProfileRepository extends MongoRepository<StaffProfile, String> {
    Optional<StaffProfile> findByUserId(String userId);

    List<StaffProfile> findBySkillsContainingAndIsAvailableTrue(Skill skill);
}
