package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.RejectSolutionRequestDTO;
import com.cognizant.Solution_service.dto.request.SolutionRequestDTO;
import com.cognizant.Solution_service.dto.request.SolutionUpdateRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import com.cognizant.Solution_service.dto.response.StatisticsResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.SolutionService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/solutions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Solutions", description = "Solution CRUD + submit-for-review + approve/reject workflow")
public class SolutionController {

    private final SolutionService solutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Solution created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> createSolution(
            @Valid @RequestBody SolutionRequestDTO request,
            @CurrentUser UUID userId) {
        SolutionResponseDTO response = solutionService.createSolution(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Solution created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get solution by ID")
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> getSolutionById(
            @Parameter(description = "Solution UUID") @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(solutionService.getSolutionById(id)));
    }

    @GetMapping("/ticket/{ticketId}")
    @Operation(summary = "Get solutions by ticket ID")
    public ResponseEntity<ApiResponse<Page<SolutionResponseDTO>>> getSolutionsByTicket(
            @Parameter(description = "Ticket identifier") @PathVariable String ticketId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(solutionService.getSolutionsByTicket(ticketId, pageable)));
    }

    @GetMapping
    @Operation(summary = "List all solutions")
    public ResponseEntity<ApiResponse<Page<SolutionResponseDTO>>> getAllSolutions(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(solutionService.getAllSolutions(pageable)));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List solutions pending approval", description = "Returns all UNDER_REVIEW solutions for admin/manager")
    public ResponseEntity<ApiResponse<Page<SolutionResponseDTO>>> getPendingSolutions(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(solutionService.getPendingSolutions(pageable)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List current user's solutions")
    public ResponseEntity<ApiResponse<Page<SolutionResponseDTO>>> getMySolutions(
            @CurrentUser UUID userId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(solutionService.getMySolutions(userId, pageable)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a solution")
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> updateSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @Valid @RequestBody SolutionUpdateRequestDTO request,
            @CurrentUser UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("Solution updated successfully",
                solutionService.updateSolution(id, request, userId)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete a solution")
    public ResponseEntity<ApiResponse<Void>> deleteSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @CurrentUser UUID userId) {
        solutionService.deleteSolution(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Solution deleted successfully", null));
    }

    @PatchMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Submit solution for review", description = "Transitions a DRAFT or REJECTED solution to UNDER_REVIEW")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution submitted for review"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Solution is not in DRAFT or REJECTED state"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> submitForReview(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @CurrentUser UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("Solution submitted for review",
                solutionService.submitForReview(id, userId)));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Approve a solution")
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> approveSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @CurrentUser UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("Solution approved successfully",
                solutionService.approveSolution(id, userId)));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Reject a solution", description = "Marks a solution as rejected with a mandatory reason")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution rejected"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Reason is required")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> rejectSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @Valid @RequestBody RejectSolutionRequestDTO request,
            @CurrentUser UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("Solution rejected successfully",
                solutionService.rejectSolution(id, userId, request.getReason())));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get solution statistics")
    public ResponseEntity<ApiResponse<StatisticsResponseDTO>> getStatistics() {
        return ResponseEntity.ok(ApiResponse.success(solutionService.getStatistics()));
    }
}
