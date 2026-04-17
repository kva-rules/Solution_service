package com.cognizant.Solution_service.service.impl;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionContributor;
import com.cognizant.Solution_service.dto.request.ContributorRequestDTO;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;
import com.cognizant.Solution_service.enums.ContributorRole;
import com.cognizant.Solution_service.exception.DuplicateResourceException;
import com.cognizant.Solution_service.exception.ResourceNotFoundException;
import com.cognizant.Solution_service.mapper.ContributorMapper;
import com.cognizant.Solution_service.repository.ContributorRepository;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.service.ContributorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ContributorServiceImpl implements ContributorService {

    private final ContributorRepository contributorRepository;
    private final SolutionRepository solutionRepository;
    private final ContributorMapper contributorMapper;

    @Override
    public ContributorResponseDTO addContributor(ContributorRequestDTO request, UUID addedBy) {
        log.info("Adding contributor {} to solution {}", request.getUserId(), request.getSolutionId());

        Solution solution = solutionRepository.findBySolutionIdAndDeletedFalse(request.getSolutionId())
                .orElseThrow(() -> new ResourceNotFoundException("Solution not found"));

        if (contributorRepository.existsBySolution_SolutionIdAndUserId(request.getSolutionId(), request.getUserId())) {
            throw new DuplicateResourceException("User is already a contributor to this solution");
        }

        SolutionContributor contributor = SolutionContributor.builder()
                .solution(solution)
                .userId(request.getUserId())
                .role(request.getRole() != null ? request.getRole() : ContributorRole.CONTRIBUTOR)
                .build();

        contributor = contributorRepository.save(contributor);
        log.info("Contributor added successfully: {}", contributor.getContributorId());

        return contributorMapper.toResponseDTO(contributor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContributorResponseDTO> getContributorsBySolutionId(UUID solutionId) {
        log.debug("Fetching contributors for solution: {}", solutionId);
        return contributorRepository.findBySolution_SolutionId(solutionId)
                .stream()
                .map(contributorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void removeContributor(UUID solutionId, UUID userId, UUID removedBy) {
        log.info("Removing contributor {} from solution {} by {}", userId, solutionId, removedBy);

        SolutionContributor contributor = contributorRepository.findBySolution_SolutionIdAndUserId(solutionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Contributor not found"));

        if (contributor.getRole() == ContributorRole.AUTHOR) {
            throw new IllegalStateException("Cannot remove the author from contributors");
        }

        contributorRepository.delete(contributor);
        log.info("Contributor removed successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isContributor(UUID solutionId, UUID userId) {
        return contributorRepository.existsBySolution_SolutionIdAndUserId(solutionId, userId);
    }
}
