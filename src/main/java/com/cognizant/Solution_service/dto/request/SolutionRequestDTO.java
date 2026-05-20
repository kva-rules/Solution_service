package com.cognizant.Solution_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionRequestDTO {

    @NotBlank(message = "Ticket ID is required")
    private String ticketId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Solution content is required")
    private String solutionContent;

    private String articleTitle;

    private String articleContent;

    private String codeSnippet;

    private String codeLanguage;
}
