package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.CommentRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.CommentResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
@Tag(name = "Solution Comments", description = "Comments on a solution")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Add a comment to a solution", description = "Creates a new comment on the solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Comment added"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<CommentResponseDTO>> addComment(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Valid @RequestBody CommentRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Adding comment to solution: {}", solutionId);
        request.setSolutionId(solutionId);
        CommentResponseDTO response = commentService.addComment(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added successfully", response));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List comments for a solution", description = "Returns all comments for a solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comments returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getComments(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId) {
        log.info("Fetching comments for solution: {}", solutionId);
        List<CommentResponseDTO> response = commentService.getCommentsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/paginated")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List paginated comments", description = "Returns paged comments for a solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comments returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getCommentsPaginated(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @PageableDefault(size = 10) Pageable pageable) {
        log.info("Fetching paginated comments for solution: {}", solutionId);
        Page<CommentResponseDTO> response = commentService.getCommentsBySolutionId(solutionId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a comment", description = "Updates the text of an existing comment")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comment updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Comment not found")
    })
    public ResponseEntity<ApiResponse<CommentResponseDTO>> updateComment(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Parameter(description = "Comment UUID") @PathVariable UUID commentId,
            @RequestBody String commentText,
            @CurrentUser UUID userId) {
        log.info("Updating comment: {}", commentId);
        CommentResponseDTO response = commentService.updateComment(commentId, commentText, userId);
        return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", response));
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete a comment", description = "Deletes a comment from the solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comment deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Comment not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Parameter(description = "Comment UUID") @PathVariable UUID commentId,
            @CurrentUser UUID userId) {
        log.info("Deleting comment: {}", commentId);
        commentService.deleteComment(commentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null));
    }
}
