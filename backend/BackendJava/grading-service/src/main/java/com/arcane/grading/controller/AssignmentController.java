package com.arcane.grading.controller;

import com.arcane.common.dto.ApiResponse;
import com.arcane.grading.model.Assignment;
import com.arcane.grading.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
@Tag(name = "Assignments", description = "Assignment management endpoints")
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a new assignment")
    public ResponseEntity<ApiResponse<Assignment>> createAssignment(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String classId,
            @RequestParam UUID teacherId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dueDate,
            @RequestParam(required = false) MultipartFile file) {
        try {
            Assignment assignment = assignmentService.createAssignment(title, description, classId, teacherId, dueDate, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(assignment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Get assignments with optional filters")
    public ResponseEntity<ApiResponse<List<Assignment>>> getAssignments(
            @RequestParam(required = false) UUID teacherId,
            @RequestParam(required = false) String classId) {
        List<Assignment> assignments = assignmentService.getAssignments(teacherId, classId);
        return ResponseEntity.ok(ApiResponse.success(assignments));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get assignment by ID")
    public ResponseEntity<ApiResponse<Assignment>> getAssignmentById(@PathVariable UUID id) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        return ResponseEntity.ok(ApiResponse.success(assignment));
    }
}
