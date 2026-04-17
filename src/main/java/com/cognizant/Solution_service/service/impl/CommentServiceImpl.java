package com.cognizant.Solution_service.service.impl;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionComment;
import com.cognizant.Solution_service.dto.request.CommentRequestDTO;
import com.cognizant.Solution_service.dto.response.CommentResponseDTO;
import com.cognizant.Solution_service.exception.ResourceNotFoundException;
import com.cognizant.Solution_service.exception.UnauthorizedException;
import com.cognizant.Solution_service.kafka.SolutionEventProducer;
import com.cognizant.Solution_service.mapper.CommentMapper;
import com.cognizant.Solution_service.repository.CommentRepository;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final SolutionRepository solutionRepository;
    private final CommentMapper commentMapper;
    private final SolutionEventProducer eventProducer;

    @Override
    public CommentResponseDTO addComment(CommentRequestDTO request, UUID userId) {
        log.info("Adding comment to solution {} by user {}", request.getSolutionId(), userId);

        Solution solution = solutionRepository.findBySolutionIdAndDeletedFalse(request.getSolutionId())
                .orElseThrow(() -> new ResourceNotFoundException("Solution not found"));

        SolutionComment comment = SolutionComment.builder()
                .solution(solution)
                .userId(userId)
                .commentText(request.getCommentText())
                .parentCommentId(request.getParentCommentId())
                .isEdited(false)
                .isDeleted(false)
                .build();

        comment = commentRepository.save(comment);
        log.info("Comment added successfully: {}", comment.getCommentId());

        eventProducer.publishSolutionCommented(solution, comment);

        return commentMapper.toResponseDTO(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsBySolutionId(UUID solutionId) {
        log.debug("Fetching comments for solution: {}", solutionId);
        return commentRepository.findBySolution_SolutionIdAndIsDeletedFalse(solutionId)
                .stream()
                .map(commentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommentResponseDTO> getCommentsBySolutionId(UUID solutionId, Pageable pageable) {
        log.debug("Fetching paginated comments for solution: {}", solutionId);
        return commentRepository.findBySolution_SolutionIdAndIsDeletedFalse(solutionId, pageable)
                .map(commentMapper::toResponseDTO);
    }

    @Override
    public CommentResponseDTO updateComment(UUID commentId, String commentText, UUID userId) {
        log.info("Updating comment {} by user {}", commentId, userId);

        SolutionComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new UnauthorizedException("You can only edit your own comments");
        }

        comment.setCommentText(commentText);
        comment.setIsEdited(true);
        comment = commentRepository.save(comment);

        log.info("Comment updated successfully");
        return commentMapper.toResponseDTO(comment);
    }

    @Override
    public void deleteComment(UUID commentId, UUID userId) {
        log.info("Deleting comment {} by user {}", commentId, userId);

        SolutionComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new UnauthorizedException("You can only delete your own comments");
        }

        comment.setIsDeleted(true);
        commentRepository.save(comment);
        log.info("Comment deleted successfully");
    }
}
