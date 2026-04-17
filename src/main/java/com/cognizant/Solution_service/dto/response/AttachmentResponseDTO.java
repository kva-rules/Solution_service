package com.cognizant.Solution_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentResponseDTO {

    private UUID attachmentId;
    private UUID solutionId;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Long fileSize;
    private UUID uploadedBy;
    private LocalDateTime uploadedAt;
}
