package com.recruitcrm.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.dto.CandidateRequestDTO;
import com.recruitcrm.demo.dto.CandidateResponseDTO;
import com.recruitcrm.demo.exception.DuplicateResourceException;
import com.recruitcrm.demo.exception.ResourceNotFoundException;
import com.recruitcrm.demo.model.Candidate;
import com.recruitcrm.demo.model.CandidateStatus;
import com.recruitcrm.demo.service.CandidateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CandidateService candidateService;

    private CandidateResponseDTO responseDTO;
    private CandidateRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        Candidate candidate = new Candidate(
                "Alice", "Smith", "alice.smith@example.com", "+1-555-0199",
                "Backend Engineer", 4, CandidateStatus.INTERVIEWING,
                new HashSet<>(Arrays.asList("Java", "PostgreSQL")),
                "Seattle", new BigDecimal("115000.00"), "Strong candidate"
        );
        candidate.setId(1L);
        candidate.setCreatedAt(LocalDateTime.now());
        candidate.setUpdatedAt(LocalDateTime.now());
        responseDTO = CandidateResponseDTO.fromEntity(candidate);

        requestDTO = new CandidateRequestDTO(
                "Alice", "Smith", "alice.smith@example.com", "+1-555-0199",
                "Backend Engineer", 4, CandidateStatus.INTERVIEWING,
                new HashSet<>(Arrays.asList("Java", "PostgreSQL")),
                "Seattle", new BigDecimal("115000.00"), "Strong candidate"
        );
    }

    @Test
    @DisplayName("POST /api/candidates - Should return 201 Created on valid candidate input")
    void testCreateCandidate_ValidInput_Returns201() throws Exception {
        when(candidateService.createCandidate(any(CandidateRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.email", is("alice.smith@example.com")))
                .andExpect(jsonPath("$.fullName", is("Alice Smith")));
    }

    @Test
    @DisplayName("POST /api/candidates - Should return 400 Bad Request on invalid candidate inputs")
    void testCreateCandidate_InvalidInput_Returns400() throws Exception {
        CandidateRequestDTO invalidDTO = new CandidateRequestDTO();
        invalidDTO.setFirstName(""); // Blank
        invalidDTO.setLastName("");  // Blank
        invalidDTO.setEmail("invalid-email-format"); // Invalid email
        invalidDTO.setYearsOfExperience(-5); // Negative experience

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.validationErrors.firstName", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.lastName", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.email", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.yearsOfExperience", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/candidates - Should return 409 Conflict when email already exists")
    void testCreateCandidate_DuplicateEmail_Returns409() throws Exception {
        when(candidateService.createCandidate(any(CandidateRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("A candidate with email 'alice.smith@example.com' already exists"));

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("already exists")));
    }

    @Test
    @DisplayName("GET /api/candidates/{id} - Should return 200 OK when candidate exists")
    void testGetCandidateById_Exists_Returns200() throws Exception {
        when(candidateService.getCandidateById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/candidates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.email", is("alice.smith@example.com")));
    }

    @Test
    @DisplayName("GET /api/candidates/{id} - Should return 404 Not Found when candidate missing")
    void testGetCandidateById_NotFound_Returns404() throws Exception {
        when(candidateService.getCandidateById(999L))
                .thenThrow(new ResourceNotFoundException("Candidate with ID 999 was not found"));

        mockMvc.perform(get("/api/candidates/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("was not found")));
    }

    @Test
    @DisplayName("PUT /api/candidates/{id} - Should return 200 OK on successful update")
    void testUpdateCandidate_Valid_Returns200() throws Exception {
        when(candidateService.updateCandidate(eq(1L), any(CandidateRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/candidates/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    @DisplayName("DELETE /api/candidates/{id} - Should return 204 No Content")
    void testDeleteCandidate_Success_Returns204() throws Exception {
        doNothing().when(candidateService).deleteCandidate(1L);

        mockMvc.perform(delete("/api/candidates/1"))
                .andExpect(status().isNoContent());

        verify(candidateService, times(1)).deleteCandidate(1L);
    }

    @Test
    @DisplayName("GET /api/candidates - Should return 200 OK with page of results for search query")
    void testSearchCandidates_Returns200() throws Exception {
        when(candidateService.searchAndFilterCandidates(any(CandidateFilterCriteria.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.singletonList(responseDTO)));

        mockMvc.perform(get("/api/candidates")
                        .param("search", "alice")
                        .param("status", "INTERVIEWING")
                        .param("minExperience", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].email", is("alice.smith@example.com")));
    }

    @Test
    @DisplayName("GET /api/candidates/statuses - Should return list of all candidate statuses")
    void testGetStatuses_Returns200() throws Exception {
        mockMvc.perform(get("/api/candidates/statuses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem("APPLIED")))
                .andExpect(jsonPath("$", hasItem("INTERVIEWING")))
                .andExpect(jsonPath("$", hasItem("HIRED")));
    }
}
