package com.estate.backend.service;

import com.estate.backend.model.*;
import com.estate.backend.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StaffService staffService;
    private final com.estate.backend.repository.UserRepository userRepository;

    @Transactional
    public Complaint createComplaint(Complaint complaint) {
        // Set initial status
        complaint.setStatus(ComplaintStatus.OPEN);

        // Auto-assignment logic
        if (complaint.getRequiredSkill() != null) {
            List<StaffProfile> availableStaff = staffService.findAvailableStaffBySkill(complaint.getRequiredSkill());

            if (!availableStaff.isEmpty()) {
                // Simple strategy: Pick the first available staff
                // Improvement: Load balancing or proximity
                StaffProfile assignedStaff = availableStaff.get(0);
                complaint.setAssignedStaff(assignedStaff.getUser());
                complaint.setStatus(ComplaintStatus.IN_PROGRESS); // Or stay OPEN but assigned

                // Mark staff as unavailable? Depending on requirements.
                // For now, let's keep them available for multiple tasks or update availability
                // staffService.updateAvailability(assignedStaff.getId(), false);
            }
        }

        return complaintRepository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public List<Complaint> getComplaintsByResident(User resident) {
        return complaintRepository.findByResident(resident);
    }

    public List<Complaint> getComplaintsByStaff(User staff) {
        return complaintRepository.findByAssignedStaff(staff);
    }

    public Complaint updateComplaintGeneric(Complaint complaint) {
        return complaintRepository.save(complaint);
    }

    public void updateStatus(String id, ComplaintStatus status) {
        complaintRepository.findById(id).ifPresent(c -> {
            c.setStatus(status);
            complaintRepository.save(c);
        });
    }

    public Complaint prioritizeComplaint(String id, Priority priority) {
        Optional<Complaint> c = complaintRepository.findById(id);
        if (c.isPresent()) {
            Complaint complaint = c.get();
            complaint.setPriority(priority);
            return complaintRepository.save(complaint);
        }
        return null; // Or throw exception
    }

    public Complaint assignComplaint(String complaintId, String staffId) {
        Optional<Complaint> c = complaintRepository.findById(complaintId);
        Optional<User> staff = userRepository.findById(staffId); // Changed to use userRepository directly

        if (c.isPresent() && staff.isPresent()) {
            Complaint complaint = c.get();
            complaint.setAssignedStaff(staff.get());
            complaint.setStatus(ComplaintStatus.IN_PROGRESS);
            return complaintRepository.save(complaint);
        }
        return null;
    }
}
