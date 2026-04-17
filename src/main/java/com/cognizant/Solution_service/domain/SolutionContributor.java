package com.cognizant.Solution_service.domain;

import com.cognizant.Solution_service.enums.ContributorRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "solution_contributors", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"solution_id", "user_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionContributor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "contributor_id", updatable = false, nullable = false)
    private UUID contributorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solution_id", nullable = false)
    private Solution solution;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ContributorRole role = ContributorRole.CONTRIBUTOR;

    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;
}
