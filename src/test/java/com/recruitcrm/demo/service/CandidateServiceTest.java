package com.recruitcrm.demo.service;

import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.dto.CandidateRequestDTO;
import com.recruitcrm.demo.dto.CandidateResponseDTO;
import com.recruitcrm.demo.exception.DuplicateResourceException;
import com.recruitcrm.demo.exception.ResourceNotFoundException;
import com.recruitcrm.demo.model.Candidate;
import com.recruitcrm.demo.model.CandidateStatus;
import com.recruitcrm.demo.repository.CandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    private Candidate sampleCandidate;
    private CandidateRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        sampleCandidate = new Candidate(
                "John", "Doe", "john.doe@example.com", "+1-555-0100",
                "Senior Java Engineer", 5, CandidateStatus.APPLIED,
                new HashSet<>(Arrays.asList("Java", "Spring Boot")),
                "New York", new BigDecimal("120000.00"), "Top candidate"
        );
        sampleCandidate.setId(1L);
        sampleCandidate.setCreatedAt(LocalDateTime.now());
        sampleCandidate.setUpdatedAt(LocalDateTime.now());

        requestDTO = new CandidateRequestDTO(
                "John", "Doe", "john.doe@example.com", "+1-555-0100",
                "Senior Java Engineer", 5, CandidateStatus.APPLIED,
                new HashSet<>(Arrays.asList("Java", "Spring Boot")),
                "New York", new BigDecimal("120000.00"), "Top candidate"
        );
    }

    @Test
    @DisplayName("Should successfully create a new candidate")
    void testCreateCandidate_Success() {
        when(candidateRepository.existsByEmailIgnoreCase(requestDTO.getEmail())).thenReturn(false);
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(invocation -> {
            Candidate candidate = invocation.getArgument(0);
            candidate.setId(1L);
            candidate.setCreatedAt(LocalDateTime.now());
            candidate.setUpdatedAt(LocalDateTime.now());
            return candidate;
        });

        CandidateResponseDTO result = candidateService.createCandidate(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(result.getFullName()).isEqualTo("John Doe");
        assertThat(result.getStatus()).isEqualTo(CandidateStatus.APPLIED);
        verify(candidateRepository, times(1)).save(any(Candidate.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when creating candidate with existing email")
    void testCreateCandidate_DuplicateEmail_ThrowsException() {
        when(candidateRepository.existsByEmailIgnoreCase(requestDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> candidateService.createCandidate(requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(candidateRepository, never()).save(any(Candidate.class));
    }

    @Test
    @DisplayName("Should retrieve candidate by ID successfully")
    void testGetCandidateById_Success() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(sampleCandidate));

        CandidateResponseDTO result = candidateService.getCandidateById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when candidate ID does not exist")
    void testGetCandidateById_NotFound_ThrowsException() {
        when(candidateRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> candidateService.getCandidateById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("was not found");
    }

    @Test
    @DisplayName("Should update candidate successfully")
    void testUpdateCandidate_Success() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(sampleCandidate));
        when(candidateRepository.existsByEmailIgnoreCaseAndIdNot(requestDTO.getEmail(), 1L)).thenReturn(false);
        when(candidateRepository.save(any(Candidate.class))).thenReturn(sampleCandidate);

        requestDTO.setCurrentTitle("Staff Software Engineer");
        requestDTO.setStatus(CandidateStatus.INTERVIEWING);

        CandidateResponseDTO result = candidateService.updateCandidate(1L, requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getCurrentTitle()).isEqualTo("Staff Software Engineer");
        assertThat(result.getStatus()).isEqualTo(CandidateStatus.INTERVIEWING);
        verify(candidateRepository).save(sampleCandidate);
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when updating email to one that already exists")
    void testUpdateCandidate_DuplicateEmail_ThrowsException() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(sampleCandidate));
        when(candidateRepository.existsByEmailIgnoreCaseAndIdNot(requestDTO.getEmail(), 1L)).thenReturn(true);

        assertThatThrownBy(() -> candidateService.updateCandidate(1L, requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(candidateRepository, never()).save(any(Candidate.class));
    }

    @Test
    @DisplayName("Should delete candidate successfully when ID exists")
    void testDeleteCandidate_Success() {
        when(candidateRepository.existsById(1L)).thenReturn(true);
        doNothing().when(candidateRepository).deleteById(1L);

        candidateService.deleteCandidate(1L);

        verify(candidateRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent candidate")
    void testDeleteCandidate_NotFound_ThrowsException() {
        when(candidateRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> candidateService.deleteCandidate(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("was not found");

        verify(candidateRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should search and filter candidates returning a page")
    void testSearchAndFilterCandidates_ReturnsPage() {
        CandidateFilterCriteria criteria = new CandidateFilterCriteria();
        criteria.setSearch("Java");
        criteria.setStatus(CandidateStatus.APPLIED);
        Pageable pageable = PageRequest.of(0, 10);

        Page<Candidate> candidatePage = new PageImpl<>(Collections.singletonList(sampleCandidate));
        when(candidateRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(candidatePage);

        Page<CandidateResponseDTO> result = candidateService.searchAndFilterCandidates(criteria, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("john.doe@example.com");
    }
}
