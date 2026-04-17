package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.SolutionVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VersionRepository extends JpaRepository<SolutionVersion, UUID> {

    List<SolutionVersion> findBySolution_SolutionIdOrderByVersionNumberDesc(UUID solutionId);

    Optional<SolutionVersion> findBySolution_SolutionIdAndVersionNumber(UUID solutionId, Integer versionNumber);

    @Query("SELECT MAX(v.versionNumber) FROM SolutionVersion v WHERE v.solution.solutionId = :solutionId")
    Optional<Integer> findMaxVersionNumber(@Param("solutionId") UUID solutionId);

    @Query("SELECT v FROM SolutionVersion v WHERE v.solution.solutionId = :solutionId ORDER BY v.versionNumber DESC LIMIT 1")
    Optional<SolutionVersion> findLatestVersion(@Param("solutionId") UUID solutionId);
}
