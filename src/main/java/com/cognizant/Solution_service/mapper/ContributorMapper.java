package com.cognizant.Solution_service.mapper;

import com.cognizant.Solution_service.domain.SolutionContributor;
import com.cognizant.Solution_service.dto.response.ContributorResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContributorMapper {

    @Mapping(source = "solution.solutionId", target = "solutionId")
    ContributorResponseDTO toResponseDTO(SolutionContributor contributor);
}
