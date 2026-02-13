package com.estate.backend.controller;

import com.estate.backend.model.LeaveRequest;
import com.estate.backend.model.User;
import com.estate.backend.service.LeaveService;
import com.estate.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LeaveController {

    private final LeaveService leaveService;
    private final UserService userService;
    
    @PostMapping
    public ResponseEntity<LeaveRequest> requestLeave(@RequestBody LeaveRequest request) {
        // Ensure staff is set correctly from request body or context
        return ResponseEntity.ok(leaveService.requestLeave(request));
    }

    @GetMapping("/pending")
    public List<LeaveRequest> getPending() {
        return leaveService.getPendingRequests();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<LeaveRequest> approve(@PathVariable String id, @RequestParam String managerId) {
        User manager = userService.getUserById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        return ResponseEntity.ok(leaveService.approveLeave(id, manager));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<LeaveRequest> reject(@PathVariable String id, @RequestParam String managerId) {
        User manager = userService.getUserById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        return ResponseEntity.ok(leaveService.rejectLeave(id, manager));
    }
}
