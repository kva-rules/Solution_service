package com.cognizant.Solution_service.mapper;

import com.cognizant.Solution_service.domain.SolutionVersion;
import com.cognizant.Solution_service.dto.response.VersionResponseDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VersionMapper {

    VersionResponseDTO toResponseDTO(SolutionVersion version);
}
