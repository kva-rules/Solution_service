package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.ContributorRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.ContributorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solutions/{solutionId}/contributors")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Contributor", description = "Contributor management APIs")
public class ContributorController {

    private final ContributorService contributorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Add a contributor to a solution")
    public ResponseEntity<ApiResponse<ContributorResponseDTO>> addContributor(
            @PathVariable UUID solutionId,
            @Valid @RequestBody ContributorRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Adding contributor to solution: {}", solutionId);
        request.setSolutionId(solutionId);
        ContributorResponseDTO response = contributorService.addContributor(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Contributor added successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all contributors for a solution")
    public ResponseEntity<ApiResponse<List<ContributorResponseDTO>>> getContributors(
            @PathVariable UUID solutionId) {
        log.info("Fetching contributors for solution: {}", solutionId);
        List<ContributorResponseDTO> response = contributorService.getContributorsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Remove a contributor from a solution")
    public ResponseEntity<ApiResponse<Void>> removeContributor(
            @PathVariable UUID solutionId,
            @PathVariable UUID userId,
            @CurrentUser UUID currentUserId) {
        log.info("Removing contributor {} from solution: {}", userId, solutionId);
        contributorService.removeContributor(solutionId, userId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Contributor removed successfully", null));
    }
}
