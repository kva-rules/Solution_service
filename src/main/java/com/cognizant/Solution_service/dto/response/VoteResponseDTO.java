package com.cognizant.Solution_service.dto.response;

import com.cognizant.Solution_service.enums.VoteType;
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
public class VoteResponseDTO {

    private UUID voteId;
    private UUID solutionId;
    private UUID userId;
    private VoteType voteType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
