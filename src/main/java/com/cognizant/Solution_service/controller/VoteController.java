package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.VoteRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.VoteResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "Vote", description = "Vote management APIs")
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Add or update a vote for a solution")
    public ResponseEntity<ApiResponse<VoteResponseDTO>> addOrUpdateVote(
            @PathVariable UUID solutionId,
            @Valid @RequestBody VoteRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Processing vote for solution: {}", solutionId);
        request.setSolutionId(solutionId);
        VoteResponseDTO response = voteService.addOrUpdateVote(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Vote recorded successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all votes for a solution")
    public ResponseEntity<ApiResponse<List<VoteResponseDTO>>> getVotes(@PathVariable UUID solutionId) {
        log.info("Fetching votes for solution: {}", solutionId);
        List<VoteResponseDTO> response = voteService.getVotesBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Remove a vote from a solution")
    public ResponseEntity<ApiResponse<Void>> removeVote(
            @PathVariable UUID solutionId,
            @CurrentUser UUID userId) {
        log.info("Removing vote for solution: {} by user: {}", solutionId, userId);
        voteService.removeVote(solutionId, userId);
        return ResponseEntity.ok(ApiResponse.success("Vote removed successfully", null));
    }
}
