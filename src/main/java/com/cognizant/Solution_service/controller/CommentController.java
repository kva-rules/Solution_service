package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.CommentRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.CommentResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solutions/{solutionId}/comments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Comment", description = "Comment management APIs")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Add a comment to a solution")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> addComment(
            @PathVariable UUID solutionId,
            @Valid @RequestBody CommentRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Adding comment to solution: {}", solutionId);
        request.setSolutionId(solutionId);
        CommentResponseDTO response = commentService.addComment(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all comments for a solution")
    public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getComments(
            @PathVariable UUID solutionId) {
        log.info("Fetching comments for solution: {}", solutionId);
        List<CommentResponseDTO> response = commentService.getCommentsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/paginated")
    @Operation(summary = "Get paginated comments for a solution")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getCommentsPaginated(
            @PathVariable UUID solutionId,
            @PageableDefault(size = 10) Pageable pageable) {
        log.info("Fetching paginated comments for solution: {}", solutionId);
        Page<CommentResponseDTO> response = commentService.getCommentsBySolutionId(solutionId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Update a comment")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> updateComment(
            @PathVariable UUID solutionId,
            @PathVariable UUID commentId,
            @RequestBody String commentText,
            @CurrentUser UUID userId) {
        log.info("Updating comment: {}", commentId);
        CommentResponseDTO response = commentService.updateComment(commentId, commentText, userId);
        return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", response));
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Delete a comment")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable UUID solutionId,
            @PathVariable UUID commentId,
            @CurrentUser UUID userId) {
        log.info("Deleting comment: {}", commentId);
        commentService.deleteComment(commentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null));
    }
}
