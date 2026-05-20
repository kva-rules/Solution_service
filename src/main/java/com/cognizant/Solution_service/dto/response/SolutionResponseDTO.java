package com.cognizant.Solution_service.dto.response;

import com.cognizant.Solution_service.enums.Status;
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
public class SolutionResponseDTO {

    private UUID solutionId;
    private String ticketId;
    private String title;
    private String solutionContent;
    private String codeSnippet;
    private String codeLanguage;
    private UUID createdBy;
    private Status status;
    private Integer currentVersion;
    private Boolean isApproved;
    private UUID approvedBy;
    private LocalDateTime approvedAt;
    private List<VersionResponseDTO> versions;
    private List<ContributorResponseDTO> contributors;
    private List<CommentResponseDTO> comments;
    private List<VoteResponseDTO> votes;
    private List<AttachmentResponseDTO> attachments;
    private String rejectionReason;
    private UUID knowledgeArticleId;
    private Integer upvoteCount;
    private Integer downvoteCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
