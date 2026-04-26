package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import com.cognizant.Solution_service.service.ContributorService;
import com.cognizant.Solution_service.service.SolutionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Solutions (Internal)", description = "Service-to-service solution lookups")
public class InternalController {

    private final SolutionService solutionService;
    private final ContributorService contributorService;

    @GetMapping("/tickets/{ticketId}/solution")
    @Operation(summary = "Get approved solution for a ticket", description = "Internal lookup used by other services")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solution returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<SolutionResponseDTO>> getSolutionByTicketId(
            @Parameter(description = "Ticket identifier") @PathVariable String ticketId) {
        log.info("Internal API: Fetching solution for ticket: {}", ticketId);
        SolutionResponseDTO response = solutionService.getSolutionByTicketIdInternal(ticketId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/solutions/{solutionId}/contributors")
    @Operation(summary = "Get contributors for a solution", description = "Internal contributor lookup")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contributors returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<List<ContributorResponseDTO>>> getContributorsBySolutionId(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId) {
        log.info("Internal API: Fetching contributors for solution: {}", solutionId);
        List<ContributorResponseDTO> response = contributorService.getContributorsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
