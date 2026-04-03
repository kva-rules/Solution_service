package com.cognizant.Solution_service.domain;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.UUID;

@Entity(name = "SolutionVotes")
@Data
public class SolutionVotes {

    @Id
    @GeneratedValue
    @Column(name = "voteId", updatable = false, nullable = false)
    private UUID voteId;

    @JoinColumn(name = "solutionId", referencedColumnName = "solutionId", nullable = false)
    private UUID solutionId;

    @JoinColumn(name = "userId", referencedColumnName = "userId", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private String voteType; // Could be an ENUM (e.g., UPVOTE, DOWNVOTE)

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date createdAt;
}