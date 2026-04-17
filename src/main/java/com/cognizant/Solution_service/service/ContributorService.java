package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.dto.request.ContributorRequestDTO;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ContributorService {

    ContributorResponseDTO addContributor(ContributorRequestDTO request, UUID addedBy);

    List<ContributorResponseDTO> getContributorsBySolutionId(UUID solutionId);

    void removeContributor(UUID solutionId, UUID userId, UUID removedBy);

    boolean isContributor(UUID solutionId, UUID userId);
}
