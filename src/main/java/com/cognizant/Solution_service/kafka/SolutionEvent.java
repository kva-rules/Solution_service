package com.cognizant.Solution_service.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionEvent {

    private String eventType;
    private UUID solutionId;
    private String ticketId;
    private String title;
    private UUID createdBy;
    private String status;
    private String rejectionReason;
    private List<UUID> contributors;
    private LocalDateTime timestamp;

    public static final String SOLUTION_CREATED = "solution.created";
    public static final String SOLUTION_UPDATED = "solution.updated";
    public static final String SOLUTION_SUBMITTED = "solution.submitted";
    public static final String SOLUTION_APPROVED = "solution.approved";
    public static final String SOLUTION_REJECTED = "solution.rejected";
    public static final String SOLUTION_COMMENTED = "solution.commented";
    public static final String SOLUTION_VOTED = "solution.voted";
}
