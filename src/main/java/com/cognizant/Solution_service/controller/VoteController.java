package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.VoteRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.VoteResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solutions/{solutionId}/votes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Solution Votes", description = "Upvote/downvote solutions")
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    // Any authenticated user can upvote/downvote a solution. We intentionally allow ROLE_USER
    // here because the demo seeds end-users who need to mark solutions as helpful — gating
    // this on ENGINEER/MANAGER/ADMIN would block normal feedback from real customers.
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Add or update a vote", description = "Records or changes the current user's vote")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vote recorded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<VoteResponseDTO>> addOrUpdateVote(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Valid @RequestBody VoteRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Processing vote for solution: {}", solutionId);
        request.setSolutionId(solutionId);
        VoteResponseDTO response = voteService.addOrUpdateVote(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Vote recorded successfully", response));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List votes for a solution", description = "Returns all votes cast on a solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Votes returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<List<VoteResponseDTO>>> getVotes(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId) {
        log.info("Fetching votes for solution: {}", solutionId);
        List<VoteResponseDTO> response = voteService.getVotesBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Remove a vote", description = "Removes the current user's vote from a solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vote removed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Vote not found")
    })
    public ResponseEntity<ApiResponse<Void>> removeVote(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @CurrentUser UUID userId) {
        log.info("Removing vote for solution: {} by user: {}", solutionId, userId);
        voteService.removeVote(solutionId, userId);
        return ResponseEntity.ok(ApiResponse.success("Vote removed successfully", null));
    }
}
