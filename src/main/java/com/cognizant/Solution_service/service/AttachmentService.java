package com.cognizant.Solution_service.service;

import com.cognizant.Solution_service.dto.request.AttachmentRequestDTO;
import com.cognizant.Solution_service.dto.response.AttachmentResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AttachmentService {

    AttachmentResponseDTO addAttachment(AttachmentRequestDTO request, UUID userId);

    AttachmentResponseDTO uploadFile(UUID solutionId, MultipartFile file, UUID userId);

    List<AttachmentResponseDTO> getAttachmentsBySolutionId(UUID solutionId);

    void deleteAttachment(UUID solutionId, UUID attachmentId, UUID userId);
}
