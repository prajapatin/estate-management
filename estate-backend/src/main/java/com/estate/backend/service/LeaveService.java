package com.estate.backend.service;

import com.estate.backend.model.LeaveRequest;
import com.estate.backend.model.LeaveStatus;
import com.estate.backend.model.User;
import com.estate.backend.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;

    public LeaveRequest requestLeave(LeaveRequest request) {
        request.setStatus(LeaveStatus.PENDING);
        return leaveRequestRepository.save(request);
    }

    public List<LeaveRequest> getLeaveRequestsByStaff(User staff) {
        return leaveRequestRepository.findByStaff(staff);
    }

    public List<LeaveRequest> getPendingRequests() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
    }

    public LeaveRequest approveLeave(String requestId, User manager) {
        return updateLeaveStatus(requestId, LeaveStatus.APPROVED, manager);
    }

    public LeaveRequest rejectLeave(String requestId, User manager) {
        return updateLeaveStatus(requestId, LeaveStatus.REJECTED, manager);
    }

    private LeaveRequest updateLeaveStatus(String requestId, LeaveStatus status, User manager) {
        return leaveRequestRepository.findById(requestId).map(request -> {
            request.setStatus(status);
            request.setApprovedBy(manager);
            return leaveRequestRepository.save(request);
        }).orElseThrow(() -> new RuntimeException("Leave request not found"));
    }
}
