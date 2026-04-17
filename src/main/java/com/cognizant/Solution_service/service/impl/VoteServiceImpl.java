package com.cognizant.Solution_service.service.impl;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionVote;
import com.cognizant.Solution_service.dto.request.VoteRequestDTO;
import com.cognizant.Solution_service.dto.response.VoteResponseDTO;
import com.cognizant.Solution_service.enums.VoteType;
import com.cognizant.Solution_service.exception.ResourceNotFoundException;
import com.cognizant.Solution_service.kafka.SolutionEventProducer;
import com.cognizant.Solution_service.mapper.VoteMapper;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.repository.VoteRepository;
import com.cognizant.Solution_service.service.VoteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VoteServiceImpl implements VoteService {

    private final VoteRepository voteRepository;
    private final SolutionRepository solutionRepository;
    private final VoteMapper voteMapper;
    private final SolutionEventProducer eventProducer;

    @Override
    public VoteResponseDTO addOrUpdateVote(VoteRequestDTO request, UUID userId) {
        log.info("Processing vote for solution {} by user {}", request.getSolutionId(), userId);

        Solution solution = solutionRepository.findBySolutionIdAndDeletedFalse(request.getSolutionId())
                .orElseThrow(() -> new ResourceNotFoundException("Solution not found"));

        Optional<SolutionVote> existingVote = voteRepository.findByUserIdAndSolution_SolutionId(userId, request.getSolutionId());

        SolutionVote vote;
        if (existingVote.isPresent()) {
            vote = existingVote.get();
            log.info("Updating existing vote from {} to {}", vote.getVoteType(), request.getVoteType());
            vote.setVoteType(request.getVoteType());
        } else {
            vote = SolutionVote.builder()
                    .solution(solution)
                    .userId(userId)
                    .voteType(request.getVoteType())
                    .build();
            log.info("Creating new vote: {}", request.getVoteType());
        }

        vote = voteRepository.save(vote);
        eventProducer.publishSolutionVoted(solution, vote);

        return voteMapper.toResponseDTO(vote);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoteResponseDTO> getVotesBySolutionId(UUID solutionId) {
        log.debug("Fetching votes for solution: {}", solutionId);
        return voteRepository.findBySolution_SolutionId(solutionId)
                .stream()
                .map(voteMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void removeVote(UUID solutionId, UUID userId) {
        log.info("Removing vote for solution {} by user {}", solutionId, userId);

        SolutionVote vote = voteRepository.findByUserIdAndSolution_SolutionId(userId, solutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found"));

        voteRepository.delete(vote);
        log.info("Vote removed successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public Long getUpvoteCount(UUID solutionId) {
        return voteRepository.countByVoteType(solutionId, VoteType.UPVOTE);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getDownvoteCount(UUID solutionId) {
        return voteRepository.countByVoteType(solutionId, VoteType.DOWNVOTE);
    }
}
