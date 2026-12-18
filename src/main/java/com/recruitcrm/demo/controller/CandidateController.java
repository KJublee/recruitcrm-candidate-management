package com.recruitcrm.demo.controller;

import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.dto.CandidateRequestDTO;
import com.recruitcrm.demo.dto.CandidateResponseDTO;
import com.recruitcrm.demo.dto.ErrorResponse;
import com.recruitcrm.demo.model.CandidateStatus;
import com.recruitcrm.demo.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "*")
@Tag(name = "Candidates", description = "Endpoints for managing, searching, and filtering candidate profiles")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping
    @Operation(summary = "Create candidate", description = "Add a new candidate profile to the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Candidate successfully created",
                    content = @Content(schema = @Schema(implementation = CandidateResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or validation failure",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Candidate with this email already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CandidateResponseDTO> createCandidate(@Valid @RequestBody CandidateRequestDTO requestDTO) {
        CandidateResponseDTO created = candidateService.createCandidate(requestDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get candidate by ID", description = "Retrieve a single candidate profile by its unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Candidate found",
                    content = @Content(schema = @Schema(implementation = CandidateResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Candidate not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CandidateResponseDTO> getCandidateById(
            @Parameter(description = "Primary key ID of candidate", example = "1") @PathVariable Long id) {
        CandidateResponseDTO candidate = candidateService.getCandidateById(id);
        return ResponseEntity.ok(candidate);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update candidate", description = "Update an existing candidate profile by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Candidate successfully updated",
                    content = @Content(schema = @Schema(implementation = CandidateResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or validation failure",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Candidate not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email conflict with another candidate",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CandidateResponseDTO> updateCandidate(
            @Parameter(description = "Primary key ID of candidate", example = "1") @PathVariable Long id,
            @Valid @RequestBody CandidateRequestDTO requestDTO) {
        CandidateResponseDTO updated = candidateService.updateCandidate(id, requestDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete candidate", description = "Remove a candidate profile from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Candidate successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Candidate not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteCandidate(
            @Parameter(description = "Primary key ID of candidate", example = "1") @PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Search and filter candidates", description = "Retrieve candidates with multi-criteria filtering, full-text search, pagination, and sorting")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List or page of candidates matching query parameters")
    })
    public ResponseEntity<Page<CandidateResponseDTO>> searchCandidates(
            @Parameter(description = "Free-text search keyword across name, email, current title, and skills")
            @RequestParam(required = false) String search,
            @Parameter(description = "Filter by recruitment status")
            @RequestParam(required = false) CandidateStatus status,
            @Parameter(description = "Minimum years of experience")
            @RequestParam(required = false) Integer minExperience,
            @Parameter(description = "Maximum years of experience")
            @RequestParam(required = false) Integer maxExperience,
            @Parameter(description = "Filter by skill")
            @RequestParam(required = false) String skill,
            @Parameter(description = "Filter by location")
            @RequestParam(required = false) String location,
            @Parameter(description = "Minimum expected salary")
            @RequestParam(required = false) BigDecimal minSalary,
            @Parameter(description = "Maximum expected salary")
            @RequestParam(required = false) BigDecimal maxSalary,
            @Parameter(description = "Page number (0-indexed)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Field to sort by (e.g., id, yearsOfExperience, expectedSalary, firstName)")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction: asc or desc")
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        CandidateFilterCriteria criteria = new CandidateFilterCriteria(
                search, status, minExperience, maxExperience, skill, location, minSalary, maxSalary
        );

        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<CandidateResponseDTO> result = candidateService.searchAndFilterCandidates(criteria, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/statuses")
    @Operation(summary = "Get candidate statuses", description = "Retrieve the list of valid candidate lifecycle status values")
    public ResponseEntity<List<CandidateStatus>> getStatuses() {
        return ResponseEntity.ok(Arrays.asList(CandidateStatus.values()));
    }
}
