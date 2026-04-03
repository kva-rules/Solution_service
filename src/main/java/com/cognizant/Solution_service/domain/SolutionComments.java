package com.cognizant.Solution_service.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

@Entity(name = "SolutionComments")
@Data
public class SolutionComments {

    @Id
    @GeneratedValue
    @column(name ="commentId" , updatable = false, nullable= false)
    private UUID commentId;

    @JoinColumn( name = "solutionId", referencedColumnName = "solutionId", nullable = false)
    private UUID solutionId;

    @JoinColumn(name = "userId", referencedColumnName = "solutionId", nullable = false)
    private UUID userId;

    @Column(columnDefenition = "Text", nullable = flase)
    private String commentText;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date createdAt;


}

