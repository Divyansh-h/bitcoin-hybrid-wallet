package com.arcane.grading.service;

import com.arcane.common.event.GradeSubmissionEvent;
import com.arcane.common.exception.ResourceNotFoundException;
import com.arcane.grading.model.Submission;
import com.arcane.grading.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Transactional
    public Submission createSubmission(UUID assignmentId, UUID studentId, MultipartFile file) throws IOException {
        String fileUrl = null;
        if (file != null && !file.isEmpty()) {
            fileUrl = saveFile(file, "submissions");
        }

        Submission submission = Submission.builder()
                .assignmentId(assignmentId)
                .studentId(studentId)
                .fileUrl(fileUrl)
                .status("pending")
                .build();

        submission = submissionRepository.save(submission);
        log.info("Created submission: {}", submission.getId());
        return submission;
    }

    public List<Submission> getPendingSubmissions() {
        return submissionRepository.findByStatus("pending");
    }

    public List<Submission> getSubmissionsByAssignment(UUID assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    public Submission getSubmissionById(UUID id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission", "id", id));
    }

    @Transactional
    public Submission gradeSubmission(UUID id, String grade, String feedback, MultipartFile gradedFile) throws IOException {
        Submission submission = getSubmissionById(id);

        // Update status to processing
        submission.setStatus("processing");
        if (gradedFile != null && !gradedFile.isEmpty()) {
            String gradedFileUrl = saveFile(gradedFile, "graded");
            submission.setGradedFileUrl(gradedFileUrl);
        }
        submission = submissionRepository.save(submission);

        // Publish to RabbitMQ for async processing
        try {
            GradeSubmissionEvent event = GradeSubmissionEvent.builder()
                    .submissionId(id)
                    .grade(grade)
                    .feedback(feedback)
                    .gradedFileUrl(submission.getGradedFileUrl())
                    .build();
            rabbitTemplate.convertAndSend("grading.exchange", "submission.grade", event);
            log.debug("Published GRADE_SUBMISSION event for: {}", id);
        } catch (Exception e) {
            log.warn("Failed to publish grade submission event", e);
        }

        return submission;
    }

    @Transactional
    public void processGrading(UUID submissionId, String grade, String feedback) {
        Submission submission = getSubmissionById(submissionId);
        submission.setGrade(grade);
        submission.setFeedback(feedback);
        submission.setStatus("graded");
        submission.setGradedAt(LocalDateTime.now());
        submissionRepository.save(submission);
        log.info("Processed grading for submission: {}", submissionId);
    }

    private String saveFile(MultipartFile file, String subDir) throws IOException {
        Path uploadPath = Paths.get(uploadDir, subDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);
        return filePath.toString();
    }
}
