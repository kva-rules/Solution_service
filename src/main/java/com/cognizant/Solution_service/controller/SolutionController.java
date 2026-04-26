package com.cognizant.Solution_service.controller;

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
@Tag(name = "Solutions", description = "Knowledge-base solution CRUD + search + accept/reject workflow")
public class SolutionController {

    private final SolutionService solutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new solution", description = "Creates a solution for a ticket")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Solution created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> createSolution(
            @Valid @RequestBody SolutionRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Creating solution for ticket: {}", request.getTicketId());
        SolutionResponseDTO response = solutionService.createSolution(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Solution created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get solution by ID", description = "Retrieves a single solution by its UUID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> getSolutionById(
            @Parameter(description = "Solution UUID") @PathVariable UUID id) {
        log.info("Fetching solution: {}", id);
        SolutionResponseDTO response = solutionService.getSolutionById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/ticket/{ticketId}")
    @Operation(summary = "Get solutions by ticket ID", description = "Returns paged solutions for a ticket")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solutions returned")
    })
    public ResponseEntity<ApiResponse<Page<SolutionResponseDTO>>> getSolutionsByTicket(
            @Parameter(description = "Ticket identifier") @PathVariable String ticketId,
            @PageableDefault(size = 10) Pageable pageable) {
        log.info("Fetching solutions for ticket: {}", ticketId);
        Page<SolutionResponseDTO> response = solutionService.getSolutionsByTicket(ticketId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List all solutions", description = "Returns a paged list of all solutions")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solutions returned")
    })
    public ResponseEntity<ApiResponse<Page<SolutionResponseDTO>>> getAllSolutions(
            @PageableDefault(size = 10) Pageable pageable) {
        log.info("Fetching all solutions");
        Page<SolutionResponseDTO> response = solutionService.getAllSolutions(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a solution", description = "Updates an existing solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> updateSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @Valid @RequestBody SolutionUpdateRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Updating solution: {}", id);
        SolutionResponseDTO response = solutionService.updateSolution(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Solution updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete a solution", description = "Deletes a solution by its UUID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @CurrentUser UUID userId) {
        log.info("Deleting solution: {}", id);
        solutionService.deleteSolution(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Solution deleted successfully", null));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Approve a solution", description = "Marks a solution as approved")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution approved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> approveSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @CurrentUser UUID userId) {
        log.info("Approving solution: {}", id);
        SolutionResponseDTO response = solutionService.approveSolution(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Solution approved successfully", response));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Reject a solution", description = "Marks a solution as rejected")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution rejected"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> rejectSolution(
            @Parameter(description = "Solution UUID") @PathVariable UUID id,
            @CurrentUser UUID userId) {
        log.info("Rejecting solution: {}", id);
        SolutionResponseDTO response = solutionService.rejectSolution(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Solution rejected successfully", response));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get solution statistics", description = "Returns aggregate solution metrics")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Statistics returned")
    })
    public ResponseEntity<ApiResponse<StatisticsResponseDTO>> getStatistics() {
        log.info("Fetching solution statistics");
        StatisticsResponseDTO response = solutionService.getStatistics();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
