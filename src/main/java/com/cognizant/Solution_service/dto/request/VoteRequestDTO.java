package com.cognizant.Solution_service.dto.request;

import com.cognizant.Solution_service.enums.VoteType;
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
public class VoteRequestDTO {

    @NotNull(message = "Solution ID is required")
    private UUID solutionId;

    @NotNull(message = "Vote type is required")
    private VoteType voteType;
}
