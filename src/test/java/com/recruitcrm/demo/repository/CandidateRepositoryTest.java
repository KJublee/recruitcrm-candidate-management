package com.recruitcrm.demo.repository;

import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.model.Candidate;
import com.recruitcrm.demo.model.CandidateStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CandidateRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CandidateRepository candidateRepository;

    private Candidate candidate1;
    private Candidate candidate2;

    @BeforeEach
    void setUp() {
        candidateRepository.deleteAll();

        candidate1 = new Candidate(
                "Lucas", "Miller", "lucas.miller@example.com", "+1-202-555-0143",
                "Backend Specialist", 5, CandidateStatus.INTERVIEWING,
                new HashSet<>(Arrays.asList("Java", "Spring Boot", "Kafka")),
                "Austin, TX", new BigDecimal("125000.00"), "Recommended by VP of Eng"
        );

        candidate2 = new Candidate(
                "Emma", "Watson", "emma.watson@example.com", "+44-20-7946-0958",
                "Frontend Engineer", 3, CandidateStatus.APPLIED,
                new HashSet<>(Arrays.asList("JavaScript", "React", "TypeScript")),
                "London, UK", new BigDecimal("85000.00"), "Portfolio verified"
        );

        entityManager.persist(candidate1);
        entityManager.persist(candidate2);
        entityManager.flush();
    }

    @Test
    @DisplayName("Should find candidate by email ignoring case")
    void testFindByEmailIgnoreCase() {
        Optional<Candidate> found = candidateRepository.findByEmailIgnoreCase("LUCAS.MILLER@EXAMPLE.COM");
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Lucas");
    }

    @Test
    @DisplayName("Should check existence by email ignoring case")
    void testExistsByEmailIgnoreCase() {
        boolean exists = candidateRepository.existsByEmailIgnoreCase("lucas.miller@example.com");
        boolean notExists = candidateRepository.existsByEmailIgnoreCase("nonexistent@example.com");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Should filter candidates by keyword search across skills")
    void testSpecification_SearchBySkillKeyword() {
        CandidateFilterCriteria criteria = new CandidateFilterCriteria();
        criteria.setSearch("kafka");

        Specification<Candidate> spec = CandidateSpecification.withCriteria(criteria);
        Page<Candidate> result = candidateRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Lucas");
    }

    @Test
    @DisplayName("Should filter candidates by experience range and status")
    void testSpecification_FilterByExperienceAndStatus() {
        CandidateFilterCriteria criteria = new CandidateFilterCriteria();
        criteria.setMinExperience(4);
        criteria.setStatus(CandidateStatus.INTERVIEWING);

        Specification<Candidate> spec = CandidateSpecification.withCriteria(criteria);
        Page<Candidate> result = candidateRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Lucas");
    }

    @Test
    @DisplayName("Should filter candidates by location substring")
    void testSpecification_FilterByLocation() {
        CandidateFilterCriteria criteria = new CandidateFilterCriteria();
        criteria.setLocation("london");

        Specification<Candidate> spec = CandidateSpecification.withCriteria(criteria);
        Page<Candidate> result = candidateRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Emma");
    }
}
