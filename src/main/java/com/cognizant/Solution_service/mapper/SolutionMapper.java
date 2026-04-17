package com.cognizant.Solution_service.mapper;

import com.cognizant.Solution_service.domain.Solution;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {VersionMapper.class, ContributorMapper.class, CommentMapper.class, VoteMapper.class, AttachmentMapper.class})
public interface SolutionMapper {

    @Mapping(target = "upvoteCount", ignore = true)
    @Mapping(target = "downvoteCount", ignore = true)
    SolutionResponseDTO toResponseDTO(Solution solution);
}
