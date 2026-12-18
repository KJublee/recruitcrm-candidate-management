package com.recruitcrm.demo.service;

import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.dto.CandidateRequestDTO;
import com.recruitcrm.demo.dto.CandidateResponseDTO;
import com.recruitcrm.demo.exception.DuplicateResourceException;
import com.recruitcrm.demo.exception.ResourceNotFoundException;
import com.recruitcrm.demo.model.Candidate;
import com.recruitcrm.demo.model.CandidateStatus;
import com.recruitcrm.demo.repository.CandidateRepository;
import com.recruitcrm.demo.repository.CandidateSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class CandidateServiceImpl implements CandidateService {

    private static final Logger log = LoggerFactory.getLogger(CandidateServiceImpl.class);

    private final CandidateRepository candidateRepository;

    public CandidateServiceImpl(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Override
    public CandidateResponseDTO createCandidate(CandidateRequestDTO requestDTO) {
        log.info("Creating candidate with email: {}", requestDTO.getEmail());

        if (candidateRepository.existsByEmailIgnoreCase(requestDTO.getEmail())) {
            throw new DuplicateResourceException(
                    "A candidate with email '" + requestDTO.getEmail() + "' already exists"
            );
        }

        Candidate candidate = new Candidate();
        candidate.setFirstName(requestDTO.getFirstName().trim());
        candidate.setLastName(requestDTO.getLastName().trim());
        candidate.setEmail(requestDTO.getEmail().trim().toLowerCase());
        candidate.setPhone(requestDTO.getPhone() != null ? requestDTO.getPhone().trim() : null);
        candidate.setCurrentTitle(requestDTO.getCurrentTitle() != null ? requestDTO.getCurrentTitle().trim() : null);
        candidate.setYearsOfExperience(requestDTO.getYearsOfExperience());
        candidate.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : CandidateStatus.APPLIED);
        candidate.setSkills(requestDTO.getSkills() != null ? new HashSet<>(requestDTO.getSkills()) : new HashSet<>());
        candidate.setLocation(requestDTO.getLocation() != null ? requestDTO.getLocation().trim() : null);
        candidate.setExpectedSalary(requestDTO.getExpectedSalary());
        candidate.setNotes(requestDTO.getNotes() != null ? requestDTO.getNotes().trim() : null);

        Candidate saved = candidateRepository.save(candidate);
        log.info("Successfully created candidate with ID: {}", saved.getId());
        return CandidateResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateResponseDTO getCandidateById(Long id) {
        log.debug("Fetching candidate with ID: {}", id);
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate with ID " + id + " was not found"));
        return CandidateResponseDTO.fromEntity(candidate);
    }

    @Override
    public CandidateResponseDTO updateCandidate(Long id, CandidateRequestDTO requestDTO) {
        log.info("Updating candidate with ID: {}", id);

        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate with ID " + id + " was not found"));

        // Check if updating email clashes with another candidate
        if (candidateRepository.existsByEmailIgnoreCaseAndIdNot(requestDTO.getEmail(), id)) {
            throw new DuplicateResourceException(
                    "A candidate with email '" + requestDTO.getEmail() + "' already exists"
            );
        }

        candidate.setFirstName(requestDTO.getFirstName().trim());
        candidate.setLastName(requestDTO.getLastName().trim());
        candidate.setEmail(requestDTO.getEmail().trim().toLowerCase());
        candidate.setPhone(requestDTO.getPhone() != null ? requestDTO.getPhone().trim() : null);
        candidate.setCurrentTitle(requestDTO.getCurrentTitle() != null ? requestDTO.getCurrentTitle().trim() : null);
        candidate.setYearsOfExperience(requestDTO.getYearsOfExperience());
        if (requestDTO.getStatus() != null) {
            candidate.setStatus(requestDTO.getStatus());
        }
        candidate.setSkills(requestDTO.getSkills() != null ? new HashSet<>(requestDTO.getSkills()) : new HashSet<>());
        candidate.setLocation(requestDTO.getLocation() != null ? requestDTO.getLocation().trim() : null);
        candidate.setExpectedSalary(requestDTO.getExpectedSalary());
        candidate.setNotes(requestDTO.getNotes() != null ? requestDTO.getNotes().trim() : null);

        Candidate updated = candidateRepository.save(candidate);
        log.info("Successfully updated candidate with ID: {}", updated.getId());
        return CandidateResponseDTO.fromEntity(updated);
    }

    @Override
    public void deleteCandidate(Long id) {
        log.info("Deleting candidate with ID: {}", id);
        if (!candidateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidate with ID " + id + " was not found");
        }
        candidateRepository.deleteById(id);
        log.info("Successfully deleted candidate with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponseDTO> searchAndFilterCandidates(CandidateFilterCriteria criteria, Pageable pageable) {
        log.debug("Searching candidates with criteria: {}", criteria);
        Specification<Candidate> specification = CandidateSpecification.withCriteria(criteria);
        Page<Candidate> candidatePage = candidateRepository.findAll(specification, pageable);
        return candidatePage.map(CandidateResponseDTO::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateResponseDTO> getAllCandidatesList() {
        return candidateRepository.findAll().stream()
                .map(CandidateResponseDTO::fromEntity)
                .toList();
    }
}
