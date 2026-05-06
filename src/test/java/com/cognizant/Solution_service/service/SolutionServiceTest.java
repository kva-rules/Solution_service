package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.dto.request.SolutionRequestDTO;
import com.cognizant.Solution_service.dto.request.SolutionUpdateRequestDTO;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import com.cognizant.Solution_service.enums.Status;
import com.cognizant.Solution_service.exception.AlreadyApprovedException;
import com.cognizant.Solution_service.exception.ResourceNotFoundException;
import com.cognizant.Solution_service.kafka.SolutionEventProducer;
import com.cognizant.Solution_service.mapper.SolutionMapper;
import com.cognizant.Solution_service.repository.ContributorRepository;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.repository.VersionRepository;
import com.cognizant.Solution_service.repository.VoteRepository;
import com.cognizant.Solution_service.service.impl.SolutionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SolutionServiceTest {

    @Mock
    private SolutionRepository solutionRepository;

    @Mock
    private VersionRepository versionRepository;

    @Mock
    private ContributorRepository contributorRepository;

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private SolutionMapper solutionMapper;

    @Mock
    private SolutionEventProducer eventProducer;

    @InjectMocks
    private SolutionServiceImpl solutionService;

    private UUID solutionId;
    private UUID userId;
    private Solution solution;
    private SolutionResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        solutionId = UUID.randomUUID();
        userId = UUID.randomUUID();

        solution = Solution.builder()
                .solutionId(solutionId)
                .ticketId("TICKET-001")
                .title("Test Solution")
                .solutionContent("Test content")
                .createdBy(userId)
                .status(Status.DRAFT)
                .currentVersion(1)
                .isApproved(false)
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        responseDTO = SolutionResponseDTO.builder()
                .solutionId(solutionId)
                .ticketId("TICKET-001")
                .title("Test Solution")
                .solutionContent("Test content")
                .createdBy(userId)
                .status(Status.DRAFT)
                .currentVersion(1)
                .isApproved(false)
                .build();
    }

    @Test
    @DisplayName("Should create solution successfully")
    void createSolution_Success() {
        SolutionRequestDTO request = SolutionRequestDTO.builder()
                .ticketId("TICKET-001")
                .title("Test Solution")
                .solutionContent("Test content")
                .build();

        when(solutionRepository.save(any(Solution.class))).thenReturn(solution);
        when(versionRepository.save(any())).thenReturn(null);
        when(contributorRepository.save(any())).thenReturn(null);
        when(solutionMapper.toResponseDTO(any(Solution.class))).thenReturn(responseDTO);
        doNothing().when(eventProducer).publishSolutionCreated(any(Solution.class));

        SolutionResponseDTO result = solutionService.createSolution(request, userId);

        assertThat(result).isNotNull();
        assertThat(result.getTicketId()).isEqualTo("TICKET-001");
        assertThat(result.getTitle()).isEqualTo("Test Solution");
        verify(solutionRepository).save(any(Solution.class));
        verify(eventProducer).publishSolutionCreated(any(Solution.class));
    }

    @Test
    @DisplayName("Should get solution by ID successfully")
    void getSolutionById_Success() {
        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(solutionMapper.toResponseDTO(solution)).thenReturn(responseDTO);
        when(voteRepository.countByVoteType(any(), any())).thenReturn(0L);

        SolutionResponseDTO result = solutionService.getSolutionById(solutionId);

        assertThat(result).isNotNull();
        assertThat(result.getSolutionId()).isEqualTo(solutionId);
        verify(solutionRepository).findBySolutionIdAndDeletedFalse(solutionId);
    }

    @Test
    @DisplayName("Should throw exception when solution not found")
    void getSolutionById_NotFound() {
        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> solutionService.getSolutionById(solutionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Solution not found");
    }

    @Test
    @DisplayName("Should update solution successfully")
    void updateSolution_Success() {
        SolutionUpdateRequestDTO request = SolutionUpdateRequestDTO.builder()
                .title("Updated Title")
                .solutionContent("Updated content")
                .changeSummary("Updated the solution")
                .build();

        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(solutionRepository.save(any(Solution.class))).thenReturn(solution);
        when(versionRepository.save(any())).thenReturn(null);
        when(contributorRepository.existsBySolution_SolutionIdAndUserId(solutionId, userId)).thenReturn(true);
        when(solutionMapper.toResponseDTO(any(Solution.class))).thenReturn(responseDTO);
        doNothing().when(eventProducer).publishSolutionUpdated(any(Solution.class));

        SolutionResponseDTO result = solutionService.updateSolution(solutionId, request, userId);

        assertThat(result).isNotNull();
        verify(solutionRepository).save(any(Solution.class));
        verify(eventProducer).publishSolutionUpdated(any(Solution.class));
    }

    @Test
    @DisplayName("Should throw exception when updating approved solution")
    void updateSolution_AlreadyApproved() {
        solution.setIsApproved(true);

        SolutionUpdateRequestDTO request = SolutionUpdateRequestDTO.builder()
                .title("Updated Title")
                .solutionContent("Updated content")
                .build();

        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));

        assertThatThrownBy(() -> solutionService.updateSolution(solutionId, request, userId))
                .isInstanceOf(AlreadyApprovedException.class);
    }

    @Test
    @DisplayName("Should delete solution successfully")
    void deleteSolution_Success() {
        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(solutionRepository.save(any(Solution.class))).thenReturn(solution);

        solutionService.deleteSolution(solutionId, userId);

        verify(solutionRepository).save(argThat(s -> s.getDeleted()));
    }

    @Test
    @DisplayName("Should approve solution successfully")
    void approveSolution_Success() {
        UUID approverId = UUID.randomUUID();

        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(solutionRepository.save(any(Solution.class))).thenReturn(solution);
        when(solutionMapper.toResponseDTO(any(Solution.class))).thenReturn(responseDTO);
        doNothing().when(eventProducer).publishSolutionApproved(any(Solution.class));

        SolutionResponseDTO result = solutionService.approveSolution(solutionId, approverId);

        assertThat(result).isNotNull();
        verify(solutionRepository).save(argThat(s -> s.getIsApproved() && s.getStatus() == Status.APPROVED));
        verify(eventProducer).publishSolutionApproved(any(Solution.class));
    }

    @Test
    @DisplayName("Should throw exception when approving already approved solution")
    void approveSolution_AlreadyApproved() {
        solution.setIsApproved(true);

        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));

        assertThatThrownBy(() -> solutionService.approveSolution(solutionId, userId))
                .isInstanceOf(AlreadyApprovedException.class);
    }

    @Test
    @DisplayName("Should reject solution successfully")
    void rejectSolution_Success() {
        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(solutionRepository.save(any(Solution.class))).thenReturn(solution);
        when(solutionMapper.toResponseDTO(any(Solution.class))).thenReturn(responseDTO);
        doNothing().when(eventProducer).publishSolutionRejected(any(Solution.class));

        SolutionResponseDTO result = solutionService.rejectSolution(solutionId, userId, "Not relevant enough");

        assertThat(result).isNotNull();
        verify(solutionRepository).save(argThat(s -> s.getStatus() == Status.REJECTED));
        verify(eventProducer).publishSolutionRejected(any(Solution.class));
    }

    @Test
    @DisplayName("Should get all solutions with pagination")
    void getAllSolutions_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Solution> solutionPage = new PageImpl<>(List.of(solution), pageable, 1);

        when(solutionRepository.findByDeletedFalse(pageable)).thenReturn(solutionPage);
        when(solutionMapper.toResponseDTO(any(Solution.class))).thenReturn(responseDTO);
        when(voteRepository.countByVoteType(any(), any())).thenReturn(0L);

        Page<SolutionResponseDTO> result = solutionService.getAllSolutions(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(solutionRepository).findByDeletedFalse(pageable);
    }

    @Test
    @DisplayName("Should get solutions by ticket ID")
    void getSolutionsByTicket_Success() {
        String ticketId = "TICKET-001";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Solution> solutionPage = new PageImpl<>(List.of(solution), pageable, 1);

        when(solutionRepository.findByTicketIdAndDeletedFalse(ticketId, pageable)).thenReturn(solutionPage);
        when(solutionMapper.toResponseDTO(any(Solution.class))).thenReturn(responseDTO);
        when(voteRepository.countByVoteType(any(), any())).thenReturn(0L);

        Page<SolutionResponseDTO> result = solutionService.getSolutionsByTicket(ticketId, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(solutionRepository).findByTicketIdAndDeletedFalse(ticketId, pageable);
    }
}
