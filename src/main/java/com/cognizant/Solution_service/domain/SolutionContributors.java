package com.cognizant.Solution_service.domain;

import com.cognizant.Solution_service.enums.Role;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.UUID;

@Entity(name = "contributors")
@Data
public class SolutionContributors {

    @Id
    @GeneratedValue
    @Column(name = "contributorId", updatable = false, nullable = false)
    private UUID contributorId;

    @JoinColumn(name = "solutionId", referencedColumnName = "solutionId", nullable = false)
    private UUID solutionId;

    @JoinColumn(name = "userId", referencedColumnName = "userId", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date joinedAt;
}