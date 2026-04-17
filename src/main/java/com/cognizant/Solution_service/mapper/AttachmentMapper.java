package com.cognizant.Solution_service.mapper;

import com.cognizant.Solution_service.domain.SolutionAttachment;
import com.cognizant.Solution_service.dto.response.AttachmentResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {

    @Mapping(source = "solution.solutionId", target = "solutionId")
    AttachmentResponseDTO toResponseDTO(SolutionAttachment attachment);
}
