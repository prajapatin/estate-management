package com.estate.backend.controller;

import com.estate.backend.model.Attendance;
import com.estate.backend.model.AttendanceStatus;
import com.estate.backend.model.User;
import com.estate.backend.service.AttendanceService;
import com.estate.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final UserService userService; // To fetch user by id if needed

    // DTO for marking attendance
    record AttendanceRequest(String staffId, AttendanceStatus status) {
    }

    @PostMapping
    public ResponseEntity<Attendance> markAttendance(@RequestBody AttendanceRequest request) {
        User staff = userService.getUserById(request.staffId())
                .orElseThrow(() -> new RuntimeException("Staff not found"));
        return ResponseEntity.ok(attendanceService.markAttendance(staff, request.status()));
    }

    @GetMapping("/{staffId}")
    public List<Attendance> getHistory(@PathVariable String staffId) {
        User staff = userService.getUserById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));
        return attendanceService.getAttendanceHistory(staff);
    }
}
