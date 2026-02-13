package com.estate.backend.controller;

import com.estate.backend.model.*;
import com.estate.backend.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Complaints", description = "Complaint management APIs")
public class ComplaintController {

    private final ComplaintService complaintService;

    @Operation(summary = "Create a new complaint")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Complaint created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid complaint data")
    })
    @PostMapping
    public ResponseEntity<Complaint> createComplaint(@RequestBody Complaint complaint) {
        return ResponseEntity.ok(complaintService.createComplaint(complaint));
    }

    @Operation(summary = "Get all complaints")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of complaints retrieved successfully")
    })
    @GetMapping
    public List<Complaint> getAllComplaints() {
        return complaintService.getAllComplaints();
    }

    @Operation(summary = "Update complaint status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "404", description = "Complaint not found")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable String id, @RequestParam ComplaintStatus status) {
        complaintService.updateStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Update complaint priority")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Priority updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid priority value"),
            @ApiResponse(responseCode = "404", description = "Complaint not found")
    })
    @PatchMapping("/{id}/priority")
    public ResponseEntity<Complaint> updatePriority(@PathVariable String id, @RequestParam Priority priority) {
        Complaint updated = complaintService.prioritizeComplaint(id, priority);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Assign a complaint to a staff member")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Complaint assigned successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid staff ID"),
            @ApiResponse(responseCode = "404", description = "Complaint or staff not found")
    })
    @PatchMapping("/{id}/assign")
    public ResponseEntity<Complaint> assignComplaint(@PathVariable String id, @RequestParam String staffId) {
        Complaint updated = complaintService.assignComplaint(id, staffId);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}
