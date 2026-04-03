package com.cognizant.Solution_service.domain;

import com.cognizant.Solution_service.enums.Status;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.UUID;

@Entity(name = "solutions")
@Data
public class Solution {

    @Id
    @GeneratedValue
    @Column(name = "solutionId", updatable = false, nullable = false)
    private UUID solutionId;

    @Column(nullable = false)
    private String ticketId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String solutionContent;

    @Column(nullable = false)
    private String createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private int version;

    @ColumnDefault(value = "false")
    private boolean isApproved;

    @ColumnDefault(value = "false")
    private boolean deleted;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;
}