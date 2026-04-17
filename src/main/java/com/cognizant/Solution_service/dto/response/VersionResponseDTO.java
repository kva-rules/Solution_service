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
public class VersionResponseDTO {

    private UUID versionId;
    private Integer versionNumber;
    private String title;
    private String content;
    private UUID editedBy;
    private String changeSummary;
    private LocalDateTime createdAt;
}
