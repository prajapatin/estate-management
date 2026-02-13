package com.estate.backend.repository;

import com.estate.backend.model.LeaveRequest;
import com.estate.backend.model.LeaveStatus;
import com.estate.backend.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRequestRepository extends MongoRepository<LeaveRequest, String> {
    List<LeaveRequest> findByStaff(User staff);

    List<LeaveRequest> findByStatus(LeaveStatus status);
}
