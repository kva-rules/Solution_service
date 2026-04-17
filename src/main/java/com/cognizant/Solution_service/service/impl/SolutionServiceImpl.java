package com.cognizant.Solution_service.service.impl;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionContributor;
import com.cognizant.Solution_service.domain.SolutionVersion;
import com.cognizant.Solution_service.dto.request.SolutionRequestDTO;
import com.cognizant.Solution_service.dto.request.SolutionUpdateRequestDTO;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import com.cognizant.Solution_service.dto.response.StatisticsResponseDTO;
import com.cognizant.Solution_service.enums.ContributorRole;
import com.cognizant.Solution_service.enums.Status;
import com.cognizant.Solution_service.enums.VoteType;
import com.cognizant.Solution_service.exception.AlreadyApprovedException;
import com.cognizant.Solution_service.exception.ResourceNotFoundException;
import com.cognizant.Solution_service.kafka.SolutionEventProducer;
import com.cognizant.Solution_service.mapper.SolutionMapper;
import com.cognizant.Solution_service.repository.ContributorRepository;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.repository.VersionRepository;
import com.cognizant.Solution_service.repository.VoteRepository;
import com.cognizant.Solution_service.service.SolutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SolutionServiceImpl implements SolutionService {

    private final SolutionRepository solutionRepository;
    private final VersionRepository versionRepository;
    private final ContributorRepository contributorRepository;
    private final VoteRepository voteRepository;
    private final SolutionMapper solutionMapper;
    private final SolutionEventProducer eventProducer;

    @Override
    public SolutionResponseDTO createSolution(SolutionRequestDTO request, UUID userId) {
        log.info("Creating solution for ticket: {} by user: {}", request.getTicketId(), userId);

        Solution solution = Solution.builder()
                .ticketId(request.getTicketId())
                .title(request.getTitle())
                .solutionContent(request.getSolutionContent())
                .createdBy(userId)
                .status(Status.DRAFT)
                .currentVersion(1)
                .isApproved(false)
                .deleted(false)
                .build();

        solution = solutionRepository.save(solution);

        SolutionVersion version = SolutionVersion.builder()
                .solution(solution)
                .versionNumber(1)
                .title(request.getTitle())
                .content(request.getSolutionContent())
                .editedBy(userId)
                .changeSummary("Initial version")
                .build();
        versionRepository.save(version);

        SolutionContributor contributor = SolutionContributor.builder()
                .solution(solution)
                .userId(userId)
                .role(ContributorRole.AUTHOR)
                .build();
        contributorRepository.save(contributor);

        log.info("Solution created successfully with ID: {}", solution.getSolutionId());
        eventProducer.publishSolutionCreated(solution);

        return solutionMapper.toResponseDTO(solution);
    }

    @Override
    public SolutionResponseDTO updateSolution(UUID solutionId, SolutionUpdateRequestDTO request, UUID userId) {
        log.info("Updating solution: {} by user: {}", solutionId, userId);

        Solution solution = findSolutionOrThrow(solutionId);

        if (solution.getIsApproved()) {
            throw new AlreadyApprovedException("Cannot update an approved solution");
        }

        int newVersionNumber = solution.getCurrentVersion() + 1;

        SolutionVersion version = SolutionVersion.builder()
                .solution(solution)
                .versionNumber(newVersionNumber)
                .title(request.getTitle())
                .content(request.getSolutionContent())
                .editedBy(userId)
                .changeSummary(request.getChangeSummary())
                .build();
        versionRepository.save(version);

        solution.setTitle(request.getTitle());
        solution.setSolutionContent(request.getSolutionContent());
        solution.setCurrentVersion(newVersionNumber);
        solution = solutionRepository.save(solution);

        if (!contributorRepository.existsBySolution_SolutionIdAndUserId(solutionId, userId)) {
            SolutionContributor contributor = SolutionContributor.builder()
                    .solution(solution)
                    .userId(userId)
                    .role(ContributorRole.CONTRIBUTOR)
                    .build();
            contributorRepository.save(contributor);
        }

        log.info("Solution updated to version: {}", newVersionNumber);
        eventProducer.publishSolutionUpdated(solution);

        return solutionMapper.toResponseDTO(solution);
    }

    @Override
    public void deleteSolution(UUID solutionId, UUID userId) {
        log.info("Deleting solution: {} by user: {}", solutionId, userId);

        Solution solution = findSolutionOrThrow(solutionId);
        solution.setDeleted(true);
        solutionRepository.save(solution);

        log.info("Solution deleted successfully: {}", solutionId);
    }

    @Override
    @Transactional(readOnly = true)
    public SolutionResponseDTO getSolutionById(UUID solutionId) {
        log.debug("Fetching solution: {}", solutionId);
        Solution solution = findSolutionOrThrow(solutionId);
        return enrichSolutionResponse(solutionMapper.toResponseDTO(solution), solution);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SolutionResponseDTO> getSolutionsByTicket(String ticketId, Pageable pageable) {
        log.debug("Fetching solutions for ticket: {}", ticketId);
        return solutionRepository.findByTicketIdAndDeletedFalse(ticketId, pageable)
                .map(solution -> enrichSolutionResponse(solutionMapper.toResponseDTO(solution), solution));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SolutionResponseDTO> getAllSolutions(Pageable pageable) {
        log.debug("Fetching all solutions");
        return solutionRepository.findByDeletedFalse(pageable)
                .map(solution -> enrichSolutionResponse(solutionMapper.toResponseDTO(solution), solution));
    }

    @Override
    public SolutionResponseDTO approveSolution(UUID solutionId, UUID approverId) {
        log.info("Approving solution: {} by manager: {}", solutionId, approverId);

        Solution solution = findSolutionOrThrow(solutionId);

        if (solution.getIsApproved()) {
            throw new AlreadyApprovedException("Solution is already approved");
        }

        solution.setIsApproved(true);
        solution.setStatus(Status.APPROVED);
        solution.setApprovedBy(approverId);
        solution.setApprovedAt(LocalDateTime.now());
        solution = solutionRepository.save(solution);

        log.info("Solution approved successfully: {}", solutionId);
        eventProducer.publishSolutionApproved(solution);

        return solutionMapper.toResponseDTO(solution);
    }

    @Override
    public SolutionResponseDTO rejectSolution(UUID solutionId, UUID rejectorId) {
        log.info("Rejecting solution: {} by manager: {}", solutionId, rejectorId);

        Solution solution = findSolutionOrThrow(solutionId);

        if (solution.getIsApproved()) {
            throw new AlreadyApprovedException("Cannot reject an already approved solution");
        }

        solution.setStatus(Status.REJECTED);
        solution = solutionRepository.save(solution);

        log.info("Solution rejected: {}", solutionId);
        eventProducer.publishSolutionRejected(solution);

        return solutionMapper.toResponseDTO(solution);
    }

    @Override
    @Transactional(readOnly = true)
    public StatisticsResponseDTO getStatistics() {
        log.debug("Fetching solution statistics");

        Long totalSolutions = solutionRepository.countAllSolutions();
        Long approvedSolutions = solutionRepository.countApprovedSolutions();
        Long pendingSolutions = solutionRepository.countByStatus(Status.UNDER_REVIEW);
        Long rejectedSolutions = solutionRepository.countByStatus(Status.REJECTED);
        Double averageVotes = voteRepository.getAverageVoteScore();

        List<Object[]> topContributorsData = contributorRepository.findTopContributors();
        List<StatisticsResponseDTO.TopContributorDTO> topContributors = topContributorsData.stream()
                .limit(10)
                .map(row -> StatisticsResponseDTO.TopContributorDTO.builder()
                        .userId((UUID) row[0])
                        .contributionCount((Long) row[1])
                        .build())
                .collect(Collectors.toList());

        return StatisticsResponseDTO.builder()
                .totalSolutions(totalSolutions)
                .approvedSolutions(approvedSolutions)
                .pendingSolutions(pendingSolutions)
                .rejectedSolutions(rejectedSolutions)
                .averageVotes(averageVotes != null ? averageVotes : 0.0)
                .topContributors(topContributors)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SolutionResponseDTO getSolutionByTicketIdInternal(String ticketId) {
        log.debug("Internal API: Fetching approved solution for ticket: {}", ticketId);
        Solution solution = solutionRepository.findApprovedSolutionByTicketId(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("No approved solution found for ticket: " + ticketId));
        return solutionMapper.toResponseDTO(solution);
    }

    private Solution findSolutionOrThrow(UUID solutionId) {
        return solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Solution not found with ID: " + solutionId));
    }

    private SolutionResponseDTO enrichSolutionResponse(SolutionResponseDTO dto, Solution solution) {
        Long upvotes = voteRepository.countByVoteType(solution.getSolutionId(), VoteType.UPVOTE);
        Long downvotes = voteRepository.countByVoteType(solution.getSolutionId(), VoteType.DOWNVOTE);
        dto.setUpvoteCount(upvotes != null ? upvotes.intValue() : 0);
        dto.setDownvoteCount(downvotes != null ? downvotes.intValue() : 0);
        return dto;
    }
}
