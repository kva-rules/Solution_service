package com.cognizant.Solution_service.dto.response;

import com.cognizant.Solution_service.enums.ContributorRole;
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
public class ContributorResponseDTO {

    private UUID contributorId;
    private UUID solutionId;
    private UUID userId;
    private ContributorRole role;
    private LocalDateTime joinedAt;
}
