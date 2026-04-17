package com.cognizant.Solution_service.kafka;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionComment;
import com.cognizant.Solution_service.domain.SolutionContributor;
import com.cognizant.Solution_service.domain.SolutionVote;
import com.library.common.event.SolutionApprovedEvent;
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

    @Value("${app.kafka.topics.solution-approved}")
    private String solutionApprovedTopic;

    @Value("${app.kafka.topics.solution-rejected}")
    private String solutionRejectedTopic;

    @Value("${app.kafka.topics.solution-commented}")
    private String solutionCommentedTopic;

    @Value("${app.kafka.topics.solution-voted}")
    private String solutionVotedTopic;

    public void publishSolutionCreated(Solution solution) {
        SolutionEvent event = buildEvent(solution, SolutionEvent.SOLUTION_CREATED);
        sendEvent(solutionCreatedTopic, event);
        log.info("Published solution.created event for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionUpdated(Solution solution) {
        SolutionEvent event = buildEvent(solution, SolutionEvent.SOLUTION_UPDATED);
        sendEvent(solutionUpdatedTopic, event);
        log.info("Published solution.updated event for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionApproved(Solution solution) {
        SolutionEvent event = buildEvent(solution, SolutionEvent.SOLUTION_APPROVED);
        sendEvent(solutionApprovedTopic, event);
        
        // Also publish SolutionApprovedEvent from common library for cross-service consumption
        List<Long> contributorIds = solution.getContributors() != null
                ? solution.getContributors().stream()
                        .map(c -> c.getUserId().getMostSignificantBits())
                        .collect(Collectors.toList())
                : List.of();
        
        SolutionApprovedEvent commonEvent = SolutionApprovedEvent.builder()
                .solutionId(solution.getSolutionId().getMostSignificantBits())
                .ticketId(solution.getTicketId() != null ? Long.parseLong(solution.getTicketId().replaceAll("[^0-9]", "").substring(0, Math.min(18, solution.getTicketId().replaceAll("[^0-9]", "").length()))) : null)
                .contributorIds(contributorIds)
                .difficulty("MEDIUM") // Default difficulty, should be fetched from ticket
                .solutionText(solution.getSolutionContent())
                .build();
        
        genericKafkaTemplate.send("solution.approved", commonEvent);
        log.info("Published solution.approved event for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionRejected(Solution solution) {
        SolutionEvent event = buildEvent(solution, SolutionEvent.SOLUTION_REJECTED);
        sendEvent(solutionRejectedTopic, event);
        log.info("Published solution.rejected event for solution: {}", solution.getSolutionId());
    }

    public void publishSolutionCommented(Solution solution, SolutionComment comment) {
        SolutionEvent event = buildEvent(solution, SolutionEvent.SOLUTION_COMMENTED);
        sendEvent(solutionCommentedTopic, event);
        log.info("Published solution.commented event for solution: {}, comment: {}", 
                solution.getSolutionId(), comment.getCommentId());
    }

    public void publishSolutionVoted(Solution solution, SolutionVote vote) {
        SolutionEvent event = buildEvent(solution, SolutionEvent.SOLUTION_VOTED);
        sendEvent(solutionVotedTopic, event);
        log.info("Published solution.voted event for solution: {}, vote: {}", 
                solution.getSolutionId(), vote.getVoteId());
    }

    private SolutionEvent buildEvent(Solution solution, String eventType) {
        return SolutionEvent.builder()
                .eventType(eventType)
                .solutionId(solution.getSolutionId())
                .ticketId(solution.getTicketId())
                .title(solution.getTitle())
                .createdBy(solution.getCreatedBy())
                .status(solution.getStatus().name())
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
