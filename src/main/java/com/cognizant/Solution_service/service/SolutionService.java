package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.dto.request.SolutionRequestDTO;
import com.cognizant.Solution_service.dto.request.SolutionUpdateRequestDTO;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import com.cognizant.Solution_service.dto.response.StatisticsResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SolutionService {

    SolutionResponseDTO createSolution(SolutionRequestDTO request, UUID userId);

    SolutionResponseDTO updateSolution(UUID solutionId, SolutionUpdateRequestDTO request, UUID userId);

    void deleteSolution(UUID solutionId, UUID userId);

    SolutionResponseDTO getSolutionById(UUID solutionId);

    Page<SolutionResponseDTO> getSolutionsByTicket(String ticketId, Pageable pageable);

    Page<SolutionResponseDTO> getAllSolutions(Pageable pageable);

    SolutionResponseDTO submitForReview(UUID solutionId, UUID userId);

    SolutionResponseDTO approveSolution(UUID solutionId, UUID approverId);

    SolutionResponseDTO rejectSolution(UUID solutionId, UUID rejectorId, String reason);

    Page<SolutionResponseDTO> getPendingSolutions(Pageable pageable);

    Page<SolutionResponseDTO> getMySolutions(UUID userId, Pageable pageable);

    StatisticsResponseDTO getStatistics();

    SolutionResponseDTO getSolutionByTicketIdInternal(String ticketId);
}
