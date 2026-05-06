package com.cognizant.Solution_service.kafka;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionComment;
import com.cognizant.Solution_service.domain.SolutionVote;
import com.library.common.event.SolutionApprovedEvent;
import com.library.common.event.SolutionRejectedEvent;
import com.library.common.event.SolutionSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class SolutionEventProducer {

    private final KafkaTemplate<String, SolutionEvent> kafkaTemplate;
    private final KafkaTemplate<String, Object> genericKafkaTemplate;

    @Value("${app.kafka.topics.solution-created}")
    private String solutionCreatedTopic;

    @Value("${app.kafka.topics.solution-updated}")
    private String solutionUpdatedTopic;

    @Value("${app.kafka.topics.solution-submitted:solution.submitted}")
    private String solutionSubmittedTopic;

    @Value("${app.kafka.topics.solution-approved}")
    private String solutionApprovedTopic;

    @Value("${app.kafka.topics.solution-rejected}")
    private String solutionRejectedTopic;

    @Value("${app.kafka.topics.solution-commented}")
    private String solutionCommentedTopic;

    @Value("${app.kafka.topics.solution-voted}")
    private String solutionVotedTopic;

    public void publishSolutionCreated(Solution solution) {
        sendEvent(solutionCreatedTopic, buildEvent(solution, SolutionEvent.SOLUTION_CREATED));
    }

    public void publishSolutionUpdated(Solution solution) {
        sendEvent(solutionUpdatedTopic, buildEvent(solution, SolutionEvent.SOLUTION_UPDATED));
    }

    public void publishSolutionSubmitted(Solution solution) {
        sendEvent(solutionSubmittedTopic, buildEvent(solution, SolutionEvent.SOLUTION_SUBMITTED));

        SolutionSubmittedEvent commonEvent = SolutionSubmittedEvent.builder()
                .solutionId(solution.getSolutionId().toString())
                .ticketId(solution.getTicketId())
                .createdBy(solution.getCreatedBy() != null ? solution.getCreatedBy().toString() : null)
                .solutionTitle(solution.getTitle())
                .build();

        genericKafkaTemplate.send("solution.submitted", commonEvent);
        log.info("Published solution.submitted for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionApproved(Solution solution) {
        sendEvent(solutionApprovedTopic, buildEvent(solution, SolutionEvent.SOLUTION_APPROVED));

        List<String> contributorIds = solution.getContributors() != null
                ? solution.getContributors().stream()
                        .map(c -> c.getUserId().toString())
                        .collect(Collectors.toList())
                : List.of();

        SolutionApprovedEvent commonEvent = SolutionApprovedEvent.builder()
                .solutionId(solution.getSolutionId().toString())
                .ticketId(solution.getTicketId())
                .contributorIds(contributorIds)
                .difficulty("MEDIUM")
                .solutionText(solution.getSolutionContent())
                .solutionTitle(solution.getTitle())
                .build();

        genericKafkaTemplate.send("solution.approved", commonEvent);
        log.info("Published solution.approved for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionRejected(Solution solution) {
        sendEvent(solutionRejectedTopic, buildEvent(solution, SolutionEvent.SOLUTION_REJECTED));

        SolutionRejectedEvent commonEvent = SolutionRejectedEvent.builder()
                .solutionId(solution.getSolutionId().toString())
                .ticketId(solution.getTicketId())
                .createdBy(solution.getCreatedBy() != null ? solution.getCreatedBy().toString() : null)
                .rejectionReason(solution.getRejectionReason())
                .solutionTitle(solution.getTitle())
                .build();

        genericKafkaTemplate.send("solution.rejected", commonEvent);
        log.info("Published solution.rejected for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionCommented(Solution solution, SolutionComment comment) {
        sendEvent(solutionCommentedTopic, buildEvent(solution, SolutionEvent.SOLUTION_COMMENTED));
    }

    public void publishSolutionVoted(Solution solution, SolutionVote vote) {
        sendEvent(solutionVotedTopic, buildEvent(solution, SolutionEvent.SOLUTION_VOTED));
    }

    private SolutionEvent buildEvent(Solution solution, String eventType) {
        return SolutionEvent.builder()
                .eventType(eventType)
                .solutionId(solution.getSolutionId())
                .ticketId(solution.getTicketId())
                .title(solution.getTitle())
                .createdBy(solution.getCreatedBy())
                .status(solution.getStatus().name())
                .rejectionReason(solution.getRejectionReason())
                .contributors(solution.getContributors() != null
                        ? solution.getContributors().stream()
                                .map(c -> c.getUserId())
                                .collect(Collectors.toList())
                        : null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private void sendEvent(String topic, SolutionEvent event) {
        kafkaTemplate.send(topic, event.getSolutionId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send event to topic {}: {}", topic, ex.getMessage());
                    }
                });
    }
}
