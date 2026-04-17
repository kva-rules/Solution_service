package com.cognizant.Solution_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponseDTO {

    private Long totalSolutions;
    private Long approvedSolutions;
    private Long pendingSolutions;
    private Long rejectedSolutions;
    private Double averageVotes;
    private List<TopContributorDTO> topContributors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopContributorDTO {
        private UUID userId;
        private Long contributionCount;
    }
}
