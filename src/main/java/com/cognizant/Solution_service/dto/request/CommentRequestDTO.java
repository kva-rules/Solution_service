package com.cognizant.Solution_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentRequestDTO {

    @NotNull(message = "Solution ID is required")
    private UUID solutionId;

    @NotBlank(message = "Comment text is required")
    private String commentText;

    private UUID parentCommentId;
}
