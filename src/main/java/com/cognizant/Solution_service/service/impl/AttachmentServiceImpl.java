package com.cognizant.Solution_service.service.impl;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.domain.SolutionAttachment;
import com.cognizant.Solution_service.dto.request.AttachmentRequestDTO;
import com.cognizant.Solution_service.dto.response.AttachmentResponseDTO;
import com.cognizant.Solution_service.exception.ResourceNotFoundException;
import com.cognizant.Solution_service.mapper.AttachmentMapper;
import com.cognizant.Solution_service.repository.AttachmentRepository;
import com.cognizant.Solution_service.repository.SolutionRepository;
import com.cognizant.Solution_service.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final SolutionRepository solutionRepository;
    private final AttachmentMapper attachmentMapper;

    @Override
    public AttachmentResponseDTO addAttachment(AttachmentRequestDTO request, UUID userId) {
        log.info("Adding attachment to solution {} by user {}", request.getSolutionId(), userId);

        Solution solution = solutionRepository.findBySolutionIdAndDeletedFalse(request.getSolutionId())
                .orElseThrow(() -> new ResourceNotFoundException("Solution not found"));

        SolutionAttachment attachment = SolutionAttachment.builder()
                .solution(solution)
                .fileName(request.getFileName())
                .fileUrl(request.getFileUrl())
                .fileType(request.getFileType())
                .fileSize(request.getFileSize())
                .uploadedBy(userId)
                .build();

        attachment = attachmentRepository.save(attachment);
        log.info("Attachment added successfully: {}", attachment.getAttachmentId());

        return attachmentMapper.toResponseDTO(attachment);
    }

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/png", "image/jpeg", "image/gif", "image/webp",
            "text/plain", "application/pdf"
    );
    private static final long MAX_FILE_BYTES = 5 * 1024 * 1024; // 5 MB

    @Override
    public AttachmentResponseDTO uploadFile(UUID solutionId, MultipartFile file, UUID userId) {
        log.info("Uploading file '{}' to solution {} by user {}", file.getOriginalFilename(), solutionId, userId);

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new IllegalArgumentException("File exceeds 5 MB limit");
        }
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("File type not allowed: " + contentType);
        }

        Solution solution = solutionRepository.findBySolutionIdAndDeletedFalse(solutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Solution not found"));

        String base64;
        try {
            base64 = Base64.getEncoder().encodeToString(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file bytes", e);
        }

        String dataUrl = "data:" + contentType + ";base64," + base64;

        SolutionAttachment attachment = SolutionAttachment.builder()
                .solution(solution)
                .fileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "file")
                .fileUrl(dataUrl)
                .fileType(contentType)
                .fileSize(file.getSize())
                .uploadedBy(userId)
                .build();

        attachment = attachmentRepository.save(attachment);
        log.info("File uploaded as attachment: {}", attachment.getAttachmentId());
        return attachmentMapper.toResponseDTO(attachment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttachmentResponseDTO> getAttachmentsBySolutionId(UUID solutionId) {
        log.debug("Fetching attachments for solution: {}", solutionId);
        return attachmentRepository.findBySolution_SolutionId(solutionId)
                .stream()
                .map(attachmentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAttachment(UUID solutionId, UUID attachmentId, UUID userId) {
        log.info("Deleting attachment {} from solution {} by user {}", attachmentId, solutionId, userId);

        SolutionAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

        if (!attachment.getSolution().getSolutionId().equals(solutionId)) {
            throw new ResourceNotFoundException("Attachment does not belong to this solution");
        }

        attachmentRepository.delete(attachment);
        log.info("Attachment deleted successfully");
    }
}
