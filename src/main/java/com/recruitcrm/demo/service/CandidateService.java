package com.recruitcrm.demo.service;

import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.dto.CandidateRequestDTO;
import com.recruitcrm.demo.dto.CandidateResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CandidateService {

    /**
     * Create and persist a new candidate profile.
     */
    CandidateResponseDTO createCandidate(CandidateRequestDTO requestDTO);

    /**
     * Retrieve a candidate profile by primary key ID.
     */
    CandidateResponseDTO getCandidateById(Long id);

    /**
     * Update an existing candidate profile.
     */
    CandidateResponseDTO updateCandidate(Long id, CandidateRequestDTO requestDTO);

    /**
     * Delete an existing candidate profile by ID.
     */
    void deleteCandidate(Long id);

    /**
     * Search and filter candidates matching multi-criteria with pagination and sorting.
     */
    Page<CandidateResponseDTO> searchAndFilterCandidates(CandidateFilterCriteria criteria, Pageable pageable);

    /**
     * Get all candidates as an unpaginated list (convenience method).
     */
    List<CandidateResponseDTO> getAllCandidatesList();
}
