package com.cognizant.Solution_service.controller;

import com.cognizant.Solution_service.dto.request.SolutionRequestDTO;
import com.cognizant.Solution_service.dto.response.SolutionResponseDTO;
import com.cognizant.Solution_service.enums.Status;
import com.cognizant.Solution_service.security.JwtTokenProvider;
import com.cognizant.Solution_service.service.SolutionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SolutionController.class)
class SolutionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SolutionService solutionService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private UUID solutionId;
    private SolutionResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        solutionId = UUID.randomUUID();
        responseDTO = SolutionResponseDTO.builder()
                .solutionId(solutionId)
                .ticketId("TICKET-001")
                .title("Test Solution")
                .solutionContent("Test content")
                .status(Status.DRAFT)
                .currentVersion(1)
                .isApproved(false)
                .build();
    }

    @Test
    @DisplayName("Should get solution by ID")
    @WithMockUser
    void getSolutionById_Success() throws Exception {
        when(solutionService.getSolutionById(solutionId)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/solutions/{id}", solutionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.solutionId").value(solutionId.toString()))
                .andExpect(jsonPath("$.data.ticketId").value("TICKET-001"));
    }

    @Test
    @DisplayName("Should get all solutions with pagination")
    @WithMockUser
    void getAllSolutions_Success() throws Exception {
        Page<SolutionResponseDTO> page = new PageImpl<>(List.of(responseDTO));
        when(solutionService.getAllSolutions(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/solutions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @DisplayName("Should create solution")
    @WithMockUser(roles = "ENGINEER")
    void createSolution_Success() throws Exception {
        SolutionRequestDTO request = SolutionRequestDTO.builder()
                .ticketId("TICKET-001")
                .title("Test Solution")
                .solutionContent("Test content")
                .build();

        when(solutionService.createSolution(any(SolutionRequestDTO.class), any(UUID.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/solutions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Solution created successfully"));
    }

    @Test
    @DisplayName("Should approve solution")
    @WithMockUser(roles = "MANAGER")
    void approveSolution_Success() throws Exception {
        responseDTO.setIsApproved(true);
        responseDTO.setStatus(Status.APPROVED);

        when(solutionService.approveSolution(eq(solutionId), any(UUID.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/solutions/{id}/approve", solutionId)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Solution approved successfully"));
    }

    @Test
    @DisplayName("Should reject solution")
    @WithMockUser(roles = "MANAGER")
    void rejectSolution_Success() throws Exception {
        responseDTO.setStatus(Status.REJECTED);

        when(solutionService.rejectSolution(eq(solutionId), any(UUID.class), anyString())).thenReturn(responseDTO);

        mockMvc.perform(put("/api/solutions/{id}/reject", solutionId)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Solution rejected successfully"));
    }

    @Test
    @DisplayName("Should delete solution")
    @WithMockUser(roles = "ENGINEER")
    void deleteSolution_Success() throws Exception {
        mockMvc.perform(delete("/api/solutions/{id}", solutionId)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Solution deleted successfully"));
    }
}
