package com.arcane.grading.repository;

import com.arcane.grading.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    List<Assignment> findByTeacherId(UUID teacherId);
    List<Assignment> findByClassId(String classId);
    List<Assignment> findByTeacherIdAndClassId(UUID teacherId, String classId);
}
