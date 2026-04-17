package com.cognizant.Solution_service.repository;

import com.cognizant.Solution_service.domain.SolutionAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AttachmentRepository extends JpaRepository<SolutionAttachment, UUID> {

    List<SolutionAttachment> findBySolution_SolutionId(UUID solutionId);

    void deleteBySolution_SolutionIdAndAttachmentId(UUID solutionId, UUID attachmentId);
}
