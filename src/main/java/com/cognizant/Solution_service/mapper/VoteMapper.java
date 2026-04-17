package com.cognizant.Solution_service.mapper;

import com.cognizant.Solution_service.domain.SolutionVote;
import com.cognizant.Solution_service.dto.response.VoteResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VoteMapper {

    @Mapping(source = "solution.solutionId", target = "solutionId")
    VoteResponseDTO toResponseDTO(SolutionVote vote);
}
