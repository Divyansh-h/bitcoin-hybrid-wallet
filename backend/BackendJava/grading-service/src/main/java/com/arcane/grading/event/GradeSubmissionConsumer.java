package com.arcane.grading.event;

import com.arcane.common.event.GradeSubmissionEvent;
import com.arcane.grading.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GradeSubmissionConsumer {

    private final SubmissionService submissionService;

    @RabbitListener(queues = "grading.queue")
    public void handleGradeSubmission(GradeSubmissionEvent event) {
        log.info("Received grade submission event: {}", event.getSubmissionId());
        try {
            submissionService.processGrading(
                    event.getSubmissionId(),
                    event.getGrade(),
                    event.getFeedback()
            );
        } catch (Exception e) {
            log.error("Failed to process grade submission event", e);
        }
    }
}
