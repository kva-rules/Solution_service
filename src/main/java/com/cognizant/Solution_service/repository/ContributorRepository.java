package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.SolutionContributor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContributorRepository extends JpaRepository<SolutionContributor, UUID> {

    List<SolutionContributor> findBySolution_SolutionId(UUID solutionId);

    Optional<SolutionContributor> findBySolution_SolutionIdAndUserId(UUID solutionId, UUID userId);

    boolean existsBySolution_SolutionIdAndUserId(UUID solutionId, UUID userId);

    void deleteBySolution_SolutionIdAndUserId(UUID solutionId, UUID userId);

    @Query("SELECT c.userId, COUNT(c) as count FROM SolutionContributor c GROUP BY c.userId ORDER BY count DESC")
    List<Object[]> findTopContributors();

    @Query("SELECT COUNT(c) FROM SolutionContributor c WHERE c.userId = :userId")
    Long countByUserId(@Param("userId") UUID userId);
}
