package com.estate.backend.repository;

import com.estate.backend.model.Complaint;
import com.estate.backend.model.ComplaintStatus;
import com.estate.backend.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends MongoRepository<Complaint, String> {
    List<Complaint> findByResident(User resident);

    List<Complaint> findByAssignedStaff(User staff);

    List<Complaint> findByStatus(ComplaintStatus status);
}
