package com.cognizant.Solution_service.domain;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.UUID;

@Entity(name = "solution_versions")
@Data
public class SolutionVersion {

    @Id
    @GeneratedValue
    @Column(name = "versionId", updatable = false, nullable = false)
    private UUID versionId;

    @JoinColumn(name = "solutionId", referencedColumnName = "solutionId", nullable = false)
    private UUID solutionId;

    @Column(nullable = false)
    private int versionNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(nullable = false)
    private String editedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date createdAt;
}