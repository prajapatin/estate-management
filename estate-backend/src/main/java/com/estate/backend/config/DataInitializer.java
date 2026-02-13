package com.estate.backend.config;

import com.estate.backend.model.*;
import com.estate.backend.repository.AttendanceRepository;
import com.estate.backend.repository.ComplaintRepository;
import com.estate.backend.repository.LeaveRequestRepository;
import com.estate.backend.repository.StaffProfileRepository;
import com.estate.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

        private final UserRepository userRepository;
        private final StaffProfileRepository staffProfileRepository;
        private final ComplaintRepository complaintRepository;
        private final AttendanceRepository attendanceRepository;
        private final LeaveRequestRepository leaveRequestRepository;

        @Override
        public void run(String... args) throws Exception {
                if (userRepository.count() == 0) {
                        // Manager
                        User manager = User.builder()
                                        .name("Mohit Manager")
                                        .email("manager@estate.com")
                                        .password("password") // In real app, hash this
                                        .role(Role.MANAGER)
                                        .build();
                        userRepository.save(manager);

                        // Resident
                        User resident = User.builder()
                                        .name("Gaurav Resident")
                                        .email("resident@estate.com")
                                        .password("password")
                                        .role(Role.RESIDENT)
                                        .build();
                        userRepository.save(resident);

                        // Staff - Plumber
                        User plumberUser = User.builder()
                                        .name("Bablu Plumber")
                                        .email("plumber@estate.com")
                                        .password("password")
                                        .role(Role.STAFF)
                                        .build();
                        userRepository.save(plumberUser);

                        StaffProfile plumberProfile = StaffProfile.builder()
                                        .user(plumberUser)
                                        .skills(Set.of(Skill.PLUMBER))
                                        .isAvailable(true)
                                        .build();
                        staffProfileRepository.save(plumberProfile);

                        // Staff - Electrician
                        User electricianUser = User.builder()
                                        .name("Asif Electrician")
                                        .email("electrician@estate.com")
                                        .password("password")
                                        .role(Role.STAFF)
                                        .build();
                        userRepository.save(electricianUser);

                        StaffProfile electricianProfile = StaffProfile.builder()
                                        .user(electricianUser)
                                        .skills(Set.of(Skill.ELECTRICIAN))
                                        .isAvailable(true)
                                        .build();
                        staffProfileRepository.save(electricianProfile);

                        // Create Complaints
                        Complaint leakySink = Complaint.builder()
                                        .title("Leaky Kitchen Sink")
                                        .description("Water is leaking from the pipe under the kitchen sink.")
                                        .resident(resident)
                                        .requiredSkill(Skill.PLUMBER)
                                        .priority(Priority.HIGH)
                                        .status(ComplaintStatus.IN_PROGRESS)
                                        .assignedStaff(plumberUser)
                                        .createdAt(LocalDateTime.now().minusDays(1))
                                        .updatedAt(LocalDateTime.now().minusDays(1))
                                        .build();
                        complaintRepository.save(leakySink);

                        Complaint sparkingSwitch = Complaint.builder()
                                        .title("Sparking Switchboard")
                                        .description("Main switchboard sparks when turning on the fan.")
                                        .resident(resident)
                                        .requiredSkill(Skill.ELECTRICIAN)
                                        .priority(Priority.CRITICAL)
                                        .status(ComplaintStatus.OPEN)
                                        // Not assigned yet
                                        .createdAt(LocalDateTime.now())
                                        .updatedAt(LocalDateTime.now())
                                        .build();
                        complaintRepository.save(sparkingSwitch);

                        // Create Attendance
                        Attendance plumberAttendance = Attendance.builder()
                                        .staff(plumberUser)
                                        .date(LocalDate.now())
                                        .status(AttendanceStatus.PRESENT)
                                        .build();
                        attendanceRepository.save(plumberAttendance);

                        Attendance electricianAttendance = Attendance.builder()
                                        .staff(electricianUser)
                                        .date(LocalDate.now())
                                        .status(AttendanceStatus.PRESENT)
                                        .build();
                        attendanceRepository.save(electricianAttendance);

                        // Create Leave Request
                        LeaveRequest leaveRequest = LeaveRequest.builder()
                                        .staff(plumberUser)
                                        .startDate(LocalDate.now().plusDays(5))
                                        .endDate(LocalDate.now().plusDays(6))
                                        .reason("Family function")
                                        .status(LeaveStatus.PENDING)
                                        .createdAt(LocalDateTime.now())
                                        .updatedAt(LocalDateTime.now())
                                        .build();
                        leaveRequestRepository.save(leaveRequest);

                        System.out.println(
                                        "Data Initialized with Manager, Resident, Staff, Complaints, Attendance, and Leave Requests.");
                }
        }
}
