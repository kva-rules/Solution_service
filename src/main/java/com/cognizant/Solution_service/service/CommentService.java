package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.dto.request.CommentRequestDTO;
import com.cognizant.Solution_service.dto.response.CommentResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CommentService {

    CommentResponseDTO addComment(CommentRequestDTO request, UUID userId);

    List<CommentResponseDTO> getCommentsBySolutionId(UUID solutionId);

    Page<CommentResponseDTO> getCommentsBySolutionId(UUID solutionId, Pageable pageable);

    CommentResponseDTO updateComment(UUID commentId, String commentText, UUID userId);

    void deleteComment(UUID commentId, UUID userId);
}
