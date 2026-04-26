package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.ContributorRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.ContributorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
@Tag(name = "Solution Contributors", description = "Engineers collaborating on a solution")
public class ContributorController {

    private final ContributorService contributorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Add a contributor to a solution", description = "Adds a user as a contributor")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Contributor added"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<ContributorResponseDTO>> addContributor(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Valid @RequestBody ContributorRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Adding contributor to solution: {}", solutionId);
        request.setSolutionId(solutionId);
        ContributorResponseDTO response = contributorService.addContributor(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Contributor added successfully", response));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List contributors for a solution", description = "Returns all contributors")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contributors returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<List<ContributorResponseDTO>>> getContributors(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId) {
        log.info("Fetching contributors for solution: {}", solutionId);
        List<ContributorResponseDTO> response = contributorService.getContributorsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Remove a contributor", description = "Removes a user from solution contributors")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contributor removed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Contributor not found")
    })
    public ResponseEntity<ApiResponse<Void>> removeContributor(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Parameter(description = "Contributor user UUID") @PathVariable UUID userId,
            @CurrentUser UUID currentUserId) {
        log.info("Removing contributor {} from solution: {}", userId, solutionId);
        contributorService.removeContributor(solutionId, userId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Contributor removed successfully", null));
    }
}
