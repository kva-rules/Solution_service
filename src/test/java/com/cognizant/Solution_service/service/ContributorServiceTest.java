package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionContributor;
import com.cognizant.Solution_service.dto.request.ContributorRequestDTO;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;
import com.cognizant.Solution_service.enums.ContributorRole;
import com.cognizant.Solution_service.enums.Status;
import com.cognizant.Solution_service.exception.DuplicateResourceException;
import com.cognizant.Solution_service.mapper.ContributorMapper;
import com.cognizant.Solution_service.repository.ContributorRepository;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.service.impl.ContributorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContributorServiceTest {

    @Mock
    private ContributorRepository contributorRepository;

    @Mock
    private SolutionRepository solutionRepository;

    @Mock
    private ContributorMapper contributorMapper;

    @InjectMocks
    private ContributorServiceImpl contributorService;

    private UUID solutionId;
    private UUID userId;
    private Solution solution;
    private SolutionContributor contributor;
    private ContributorResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        solutionId = UUID.randomUUID();
        userId = UUID.randomUUID();

        solution = Solution.builder()
                .solutionId(solutionId)
                .ticketId("TICKET-001")
                .title("Test Solution")
                .status(Status.DRAFT)
                .build();

        contributor = SolutionContributor.builder()
                .contributorId(UUID.randomUUID())
                .solution(solution)
                .userId(userId)
                .role(ContributorRole.CONTRIBUTOR)
                .joinedAt(LocalDateTime.now())
                .build();

        responseDTO = ContributorResponseDTO.builder()
                .contributorId(contributor.getContributorId())
                .solutionId(solutionId)
                .userId(userId)
                .role(ContributorRole.CONTRIBUTOR)
                .build();
    }

    @Test
    @DisplayName("Should add contributor successfully")
    void addContributor_Success() {
        ContributorRequestDTO request = ContributorRequestDTO.builder()
                .solutionId(solutionId)
                .userId(userId)
                .role(ContributorRole.CONTRIBUTOR)
                .build();

        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(contributorRepository.existsBySolution_SolutionIdAndUserId(solutionId, userId)).thenReturn(false);
        when(contributorRepository.save(any(SolutionContributor.class))).thenReturn(contributor);
        when(contributorMapper.toResponseDTO(any(SolutionContributor.class))).thenReturn(responseDTO);

        ContributorResponseDTO result = contributorService.addContributor(request, UUID.randomUUID());

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        verify(contributorRepository).save(any(SolutionContributor.class));
    }

    @Test
    @DisplayName("Should throw exception when contributor already exists")
    void addContributor_AlreadyExists() {
        ContributorRequestDTO request = ContributorRequestDTO.builder()
                .solutionId(solutionId)
                .userId(userId)
                .build();

        when(solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)).thenReturn(Optional.of(solution));
        when(contributorRepository.existsBySolution_SolutionIdAndUserId(solutionId, userId)).thenReturn(true);

        assertThatThrownBy(() -> contributorService.addContributor(request, UUID.randomUUID()))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("Should get contributors by solution ID")
    void getContributorsBySolutionId_Success() {
        when(contributorRepository.findBySolution_SolutionId(solutionId)).thenReturn(List.of(contributor));
        when(contributorMapper.toResponseDTO(any(SolutionContributor.class))).thenReturn(responseDTO);

        List<ContributorResponseDTO> result = contributorService.getContributorsBySolutionId(solutionId);

        assertThat(result).hasSize(1);
        verify(contributorRepository).findBySolution_SolutionId(solutionId);
    }

    @Test
    @DisplayName("Should remove contributor successfully")
    void removeContributor_Success() {
        when(contributorRepository.findBySolution_SolutionIdAndUserId(solutionId, userId))
                .thenReturn(Optional.of(contributor));

        contributorService.removeContributor(solutionId, userId, UUID.randomUUID());

        verify(contributorRepository).delete(contributor);
    }

    @Test
    @DisplayName("Should throw exception when removing author")
    void removeContributor_CannotRemoveAuthor() {
        contributor.setRole(ContributorRole.AUTHOR);

        when(contributorRepository.findBySolution_SolutionIdAndUserId(solutionId, userId))
                .thenReturn(Optional.of(contributor));

        assertThatThrownBy(() -> contributorService.removeContributor(solutionId, userId, UUID.randomUUID()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot remove the author");
    }

    @Test
    @DisplayName("Should check if user is contributor")
    void isContributor_Success() {
        when(contributorRepository.existsBySolution_SolutionIdAndUserId(solutionId, userId)).thenReturn(true);

        boolean result = contributorService.isContributor(solutionId, userId);

        assertThat(result).isTrue();
    }
}
