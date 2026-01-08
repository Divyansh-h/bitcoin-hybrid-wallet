package com.arcane.grading.service;

import com.arcane.grading.model.Assignment;
import com.arcane.grading.repository.AssignmentRepository;
import com.arcane.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Transactional
    public Assignment createAssignment(String title, String description, String classId,
                                        UUID teacherId, LocalDateTime dueDate, MultipartFile file) throws IOException {
        String fileUrl = null;
        if (file != null && !file.isEmpty()) {
            fileUrl = saveFile(file, "assignments");
        }

        Assignment assignment = Assignment.builder()
                .title(title)
                .description(description)
                .classId(classId)
                .teacherId(teacherId)
                .dueDate(dueDate)
                .fileUrl(fileUrl)
                .build();

        assignment = assignmentRepository.save(assignment);
        log.info("Created assignment: {}", assignment.getId());
        return assignment;
    }

    public List<Assignment> getAssignments(UUID teacherId, String classId) {
        if (teacherId != null && classId != null) {
            return assignmentRepository.findByTeacherIdAndClassId(teacherId, classId);
        } else if (teacherId != null) {
            return assignmentRepository.findByTeacherId(teacherId);
        } else if (classId != null) {
            return assignmentRepository.findByClassId(classId);
        }
        return assignmentRepository.findAll();
    }

    public Assignment getAssignmentById(UUID id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", id));
    }

    private String saveFile(MultipartFile file, String subDir) throws IOException {
        Path uploadPath = Paths.get(uploadDir, subDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);
        log.debug("Saved file: {}", filePath);
        return filePath.toString();
    }
}
