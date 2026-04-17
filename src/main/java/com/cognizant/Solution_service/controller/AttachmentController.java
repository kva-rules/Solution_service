package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.AttachmentRequestDTO;
import com.cognizant.Solution_service.dto.response.ApiResponse;
import com.cognizant.Solution_service.dto.response.AttachmentResponseDTO;
import com.cognizant.Solution_service.security.CurrentUser;
import com.cognizant.Solution_service.service.AttachmentService;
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
@RequestMapping("/api/solutions/{solutionId}/attachments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Attachment", description = "Attachment management APIs")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Add an attachment to a solution")
    public ResponseEntity<ApiResponse<AttachmentResponseDTO>> addAttachment(
            @PathVariable UUID solutionId,
            @Valid @RequestBody AttachmentRequestDTO request,
            @CurrentUser UUID userId) {
        log.info("Adding attachment to solution: {}", solutionId);
        request.setSolutionId(solutionId);
        AttachmentResponseDTO response = attachmentService.addAttachment(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attachment added successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all attachments for a solution")
    public ResponseEntity<ApiResponse<List<AttachmentResponseDTO>>> getAttachments(
            @PathVariable UUID solutionId) {
        log.info("Fetching attachments for solution: {}", solutionId);
        List<AttachmentResponseDTO> response = attachmentService.getAttachmentsBySolutionId(solutionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{attachmentId}")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Delete an attachment from a solution")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(
            @PathVariable UUID solutionId,
            @PathVariable UUID attachmentId,
            @CurrentUser UUID userId) {
        log.info("Deleting attachment: {} from solution: {}", attachmentId, solutionId);
        attachmentService.deleteAttachment(solutionId, attachmentId, userId);
        return ResponseEntity.ok(ApiResponse.success("Attachment deleted successfully", null));
    }
}
