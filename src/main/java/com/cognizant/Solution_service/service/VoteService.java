package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.dto.request.VoteRequestDTO;
import com.cognizant.Solution_service.dto.response.VoteResponseDTO;

import java.util.List;
import java.util.UUID;

public interface VoteService {

    VoteResponseDTO addOrUpdateVote(VoteRequestDTO request, UUID userId);

    List<VoteResponseDTO> getVotesBySolutionId(UUID solutionId);

    void removeVote(UUID solutionId, UUID userId);

    Long getUpvoteCount(UUID solutionId);

    Long getDownvoteCount(UUID solutionId);
}
