package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.SolutionVote;
import com.cognizant.Solution_service.enums.VoteType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoteRepository extends JpaRepository<SolutionVote, UUID> {

    Optional<SolutionVote> findByUserIdAndSolution_SolutionId(UUID userId, UUID solutionId);

    List<SolutionVote> findBySolution_SolutionId(UUID solutionId);

    boolean existsByUserIdAndSolution_SolutionId(UUID userId, UUID solutionId);

    @Query("SELECT COUNT(v) FROM SolutionVote v WHERE v.solution.solutionId = :solutionId AND v.voteType = :voteType")
    Long countByVoteType(@Param("solutionId") UUID solutionId, @Param("voteType") VoteType voteType);

    @Query("SELECT AVG(CASE WHEN v.voteType = 'UPVOTE' THEN 1 ELSE -1 END) FROM SolutionVote v")
    Double getAverageVoteScore();

    @Query("SELECT COUNT(v) FROM SolutionVote v WHERE v.solution.solutionId = :solutionId")
    Long countBySolutionId(@Param("solutionId") UUID solutionId);
}
