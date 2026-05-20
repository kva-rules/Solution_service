package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.AttachmentRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.AttachmentResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solutions/{solutionId}/attachments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Solution Attachments", description = "File attachments on solutions")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Upload a file attachment", description = "Uploads a file (image, PDF, text) and attaches it to a solution. Max 5 MB.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "File uploaded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid file type or size"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<AttachmentResponseDTO>> uploadFile(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @RequestParam("file") MultipartFile file,
            @CurrentUser UUID userId) {
        log.info("File upload request for solution: {}", solutionId);
        AttachmentResponseDTO response = attachmentService.uploadFile(solutionId, file, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("File uploaded successfully", response));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Add an attachment by URL", description = "Adds a file attachment to a solution by URL")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attachment added"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<AttachmentResponseDTO>> addAttachment(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Valid @RequestBody AttachmentRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Adding attachment to solution: {}", solutionId);
        request.setSolutionId(solutionId);
        AttachmentResponseDTO response = attachmentService.addAttachment(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attachment added successfully", response));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List attachments", description = "Returns all attachments for a solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attachments returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Solution not found")
    })
    public ResponseEntity<ApiResponse<List<AttachmentResponseDTO>>> getAttachments(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId) {
        log.info("Fetching attachments for solution: {}", solutionId);
        List<AttachmentResponseDTO> response = attachmentService.getAttachmentsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{attachmentId}")
    @PreAuthorize("hasAnyRole('USER', 'ENGINEER', 'MANAGER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete an attachment", description = "Deletes an attachment from the solution")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attachment deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Attachment not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(
            @Parameter(description = "Solution UUID") @PathVariable UUID solutionId,
            @Parameter(description = "Attachment UUID") @PathVariable UUID attachmentId,
            @CurrentUser UUID userId) {
        log.info("Deleting attachment: {} from solution: {}", attachmentId, solutionId);
        attachmentService.deleteAttachment(solutionId, attachmentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Attachment deleted successfully", null));
    }
}
