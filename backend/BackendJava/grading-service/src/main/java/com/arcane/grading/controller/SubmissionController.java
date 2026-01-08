package com.arcane.grading.controller;

import com.arcane.common.dto.ApiResponse;
import com.arcane.grading.model.Submission;
import com.arcane.grading.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/submissions")
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Submission management endpoints")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a new submission")
    public ResponseEntity<ApiResponse<Submission>> createSubmission(
            @RequestParam UUID assignmentId,
            @RequestParam UUID studentId,
            @RequestParam(required = false) MultipartFile file) {
        try {
            Submission submission = submissionService.createSubmission(assignmentId, studentId, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(submission));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending submissions")
    public ResponseEntity<ApiResponse<List<Submission>>> getPendingSubmissions() {
        List<Submission> submissions = submissionService.getPendingSubmissions();
        return ResponseEntity.ok(ApiResponse.success(submissions));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get submission by ID")
    public ResponseEntity<ApiResponse<Submission>> getSubmissionById(@PathVariable UUID id) {
        Submission submission = submissionService.getSubmissionById(id);
        return ResponseEntity.ok(ApiResponse.success(submission));
    }

    @PostMapping(value = "/{id}/grade", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Grade a submission (async)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> gradeSubmission(
            @PathVariable UUID id,
            @RequestParam String grade,
            @RequestParam(required = false) String feedback,
            @RequestParam(required = false) MultipartFile gradedFile) {
        try {
            submissionService.gradeSubmission(id, grade, feedback, gradedFile);
            return ResponseEntity.ok(ApiResponse.success("Grading submitted for processing",
                    Map.of("status", "processing", "submissionId", id)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
