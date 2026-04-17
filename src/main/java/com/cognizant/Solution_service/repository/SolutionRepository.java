package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SolutionRepository extends JpaRepository<Solution, UUID> {

    Page<Solution> findByDeletedFalse(Pageable pageable);

    Page<Solution> findByTicketIdAndDeletedFalse(String ticketId, Pageable pageable);

    List<Solution> findByTicketIdAndDeletedFalse(String ticketId);

    Optional<Solution> findBySolutionIdAndDeletedFalse(UUID solutionId);

    List<Solution> findByIsApprovedAndDeletedFalse(Boolean isApproved);

    Page<Solution> findByStatusAndDeletedFalse(Status status, Pageable pageable);

    @Query("SELECT s FROM Solution s WHERE s.createdBy = :userId AND s.deleted = false")
    Page<Solution> findByCreatedBy(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Solution s WHERE s.deleted = false")
    Long countAllSolutions();

    @Query("SELECT COUNT(s) FROM Solution s WHERE s.isApproved = true AND s.deleted = false")
    Long countApprovedSolutions();

    @Query("SELECT COUNT(s) FROM Solution s WHERE s.status = :status AND s.deleted = false")
    Long countByStatus(@Param("status") Status status);

    @Query("SELECT s FROM Solution s WHERE s.ticketId = :ticketId AND s.isApproved = true AND s.deleted = false")
    Optional<Solution> findApprovedSolutionByTicketId(@Param("ticketId") String ticketId);
}
