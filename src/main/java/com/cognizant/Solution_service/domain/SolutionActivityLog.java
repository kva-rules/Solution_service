package com.cognizant.Solution_service.domain;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.UUID;

@Entity(name = "Solution Activity Log")
@Data
public class SolutionActivityLog {

    @Id
    @GeneratedValue
    @Column(name = "activityId", updatable = false, nullable = false)
    private UUID activityId;

    @JoinColumn(name = "solutionId", referencedColumnName = "solutionId", nullable = false)
    private UUID solutionId;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String performedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date createdAt;
}