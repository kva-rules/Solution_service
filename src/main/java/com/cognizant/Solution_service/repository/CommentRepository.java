package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.SolutionComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<SolutionComment, UUID> {

    List<SolutionComment> findBySolution_SolutionIdAndIsDeletedFalse(UUID solutionId);

    Page<SolutionComment> findBySolution_SolutionIdAndIsDeletedFalse(UUID solutionId, Pageable pageable);

    List<SolutionComment> findBySolution_SolutionIdAndParentCommentIdIsNullAndIsDeletedFalse(UUID solutionId);

    List<SolutionComment> findByParentCommentIdAndIsDeletedFalse(UUID parentCommentId);

    Long countBySolution_SolutionIdAndIsDeletedFalse(UUID solutionId);
}
