package com.estate.backend.service;

import com.estate.backend.model.Attendance;
import com.estate.backend.model.AttendanceStatus;
import com.estate.backend.model.User;
import com.estate.backend.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StaffService staffService; // To update availability if needed

    public Attendance markAttendance(User staff, AttendanceStatus status) {
        LocalDate today = LocalDate.now();
        Optional<Attendance> existing = attendanceRepository.findByStaffAndDate(staff, today);

        Attendance attendance;
        if (existing.isPresent()) {
            attendance = existing.get();
            attendance.setStatus(status);
        } else {
            attendance = Attendance.builder()
                    .staff(staff)
                    .date(today)
                    .status(status)
                    .build();
        }

        // If staff is present, mark as available, else unavailable
        boolean isAvailable = status == AttendanceStatus.PRESENT;
        staffService.updateAvailability(staff.getId(), isAvailable);

        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getAttendanceHistory(User staff) {
        return attendanceRepository.findByStaff(staff);
    }
}
