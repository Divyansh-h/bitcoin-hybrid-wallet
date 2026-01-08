package com.arcane.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeSubmissionEvent implements Serializable {
    private UUID submissionId;
    private String grade;
    private String feedback;
    private String gradedFileUrl;
}
