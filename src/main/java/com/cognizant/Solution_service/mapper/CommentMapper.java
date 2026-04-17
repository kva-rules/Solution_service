package com.cognizant.Solution_service.mapper;

import com.cognizant.Solution_service.domain.SolutionComment;
import com.cognizant.Solution_service.dto.response.CommentResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(source = "solution.solutionId", target = "solutionId")
    CommentResponseDTO toResponseDTO(SolutionComment comment);
}
