package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.enums.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class SolutionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SolutionRepository solutionRepository;

    private Solution solution;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        solution = Solution.builder()
                .ticketId("TICKET-001")
                .title("Test Solution")
                .solutionContent("Test content")
                .createdBy(userId)
                .status(Status.DRAFT)
                .currentVersion(1)
                .isApproved(false)
                .deleted(false)
                .build();

        entityManager.persistAndFlush(solution);
    }

    @Test
    @DisplayName("Should find solution by ID when not deleted")
    void findBySolutionIdAndDeletedFalse_Success() {
        Optional<Solution> found = solutionRepository.findBySolutionIdAndDeletedFalse(solution.getSolutionId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Test Solution");
    }

    @Test
    @DisplayName("Should not find deleted solution")
    void findBySolutionIdAndDeletedFalse_NotFoundWhenDeleted() {
        solution.setDeleted(true);
        entityManager.persistAndFlush(solution);

        Optional<Solution> found = solutionRepository.findBySolutionIdAndDeletedFalse(solution.getSolutionId());

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find solutions by ticket ID")
    void findByTicketIdAndDeletedFalse_Success() {
        List<Solution> found = solutionRepository.findByTicketIdAndDeletedFalse("TICKET-001");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getTicketId()).isEqualTo("TICKET-001");
    }

    @Test
    @DisplayName("Should find solutions by ticket ID with pagination")
    void findByTicketIdAndDeletedFalse_WithPagination() {
        Page<Solution> found = solutionRepository.findByTicketIdAndDeletedFalse("TICKET-001", PageRequest.of(0, 10));

        assertThat(found.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should find approved solutions")
    void findByIsApprovedAndDeletedFalse_Success() {
        solution.setIsApproved(true);
        entityManager.persistAndFlush(solution);

        List<Solution> found = solutionRepository.findByIsApprovedAndDeletedFalse(true);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getIsApproved()).isTrue();
    }

    @Test
    @DisplayName("Should find solutions by status")
    void findByStatusAndDeletedFalse_Success() {
        Page<Solution> found = solutionRepository.findByStatusAndDeletedFalse(Status.DRAFT, PageRequest.of(0, 10));

        assertThat(found.getContent()).hasSize(1);
        assertThat(found.getContent().get(0).getStatus()).isEqualTo(Status.DRAFT);
    }

    @Test
    @DisplayName("Should count all solutions")
    void countAllSolutions_Success() {
        Long count = solutionRepository.countAllSolutions();

        assertThat(count).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should count approved solutions")
    void countApprovedSolutions_Success() {
        solution.setIsApproved(true);
        entityManager.persistAndFlush(solution);

        Long count = solutionRepository.countApprovedSolutions();

        assertThat(count).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should find approved solution by ticket ID")
    void findApprovedSolutionByTicketId_Success() {
        solution.setIsApproved(true);
        entityManager.persistAndFlush(solution);

        Optional<Solution> found = solutionRepository.findApprovedSolutionByTicketId("TICKET-001");

        assertThat(found).isPresent();
        assertThat(found.get().getIsApproved()).isTrue();
    }
}
