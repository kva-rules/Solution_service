package com.cognizant.Solution_service.domain;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.UUID;

@Entity(name = "SolutionAttachments")
@Data
public class SolutionAttachments {

    @Id
    @GeneratedValue
    @Column(name = "attachmentId", updatable = false, nullable = false)
    private UUID attachmentId;

    @JoinColumn(name = "solutionId", referencedColumnName = "solutionId", nullable = false)
    private UUID solutionId;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileUrl;

    @Column(nullable = false)
    private String uploadedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date uploadedAt;
}