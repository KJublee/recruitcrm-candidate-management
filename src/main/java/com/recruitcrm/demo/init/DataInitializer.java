package com.recruitcrm.demo.init;

import com.recruitcrm.demo.model.Candidate;
import com.recruitcrm.demo.model.CandidateStatus;
import com.recruitcrm.demo.repository.CandidateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CandidateRepository candidateRepository;

    public DataInitializer(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void run(String... args) {
        if (candidateRepository.count() == 0) {
            log.info("No candidates found in database. Seeding initial candidate data...");

            List<Candidate> sampleCandidates = Arrays.asList(
                    new Candidate(
                            "Aarav", "Sharma", "aarav.sharma@example.com", "+91-9876543210",
                            "Senior Backend Engineer", 6, CandidateStatus.INTERVIEWING,
                            new HashSet<>(Arrays.asList("Java", "Spring Boot", "Microservices", "PostgreSQL", "Docker")),
                            "Bengaluru, India", new BigDecimal("120000.00"),
                            "Cleared round 1 technical interview. Strong system design acumen."
                    ),
                    new Candidate(
                            "Sophia", "Chen", "sophia.chen@example.com", "+1-415-555-0134",
                            "Lead Full Stack Developer", 8, CandidateStatus.OFFERED,
                            new HashSet<>(Arrays.asList("Java", "React", "TypeScript", "AWS", "GraphQL")),
                            "San Francisco, USA", new BigDecimal("165000.00"),
                            "Offer extended for Principal Tech Lead role. Awaiting acceptance."
                    ),
                    new Candidate(
                            "Carlos", "Rodriguez", "carlos.r@example.com", "+34-91-1234567",
                            "Java Software Engineer", 3, CandidateStatus.SCREENING,
                            new HashSet<>(Arrays.asList("Java", "Spring Data", "REST API", "Git", "JUnit")),
                            "Madrid, Spain", new BigDecimal("75000.00"),
                            "Solid foundation in OOP and unit testing. Screening scheduled for Friday."
                    ),
                    new Candidate(
                            "Priya", "Nair", "priya.nair@example.com", "+91-9988776655",
                            "Cloud Solutions Architect", 10, CandidateStatus.HIRED,
                            new HashSet<>(Arrays.asList("Java", "Kubernetes", "AWS", "Terraform", "Kafka")),
                            "Pune, India", new BigDecimal("180000.00"),
                            "Successfully onboarded into Cloud Infrastructure group."
                    ),
                    new Candidate(
                            "Liam", "O'Connor", "liam.oconnor@example.com", "+353-1-496-0123",
                            "Backend Java Developer", 4, CandidateStatus.APPLIED,
                            new HashSet<>(Arrays.asList("Java", "Hibernate", "MySQL", "Spring Security")),
                            "Dublin, Ireland", new BigDecimal("85000.00"),
                            "Applied via referral. Resume reviewed by recruiting manager."
                    ),
                    new Candidate(
                            "Elena", "Rostova", "elena.rostova@example.com", "+49-30-123456",
                            "DevOps & Platform Engineer", 5, CandidateStatus.REJECTED,
                            new HashSet<>(Arrays.asList("Docker", "Kubernetes", "Python", "CI/CD", "Linux")),
                            "Berlin, Germany", new BigDecimal("95000.00"),
                            "Lacks required Java backend experience for this specific vacancy."
                    )
            );

            candidateRepository.saveAll(sampleCandidates);
            log.info("Successfully seeded {} initial candidates.", sampleCandidates.size());
        } else {
            log.info("Database already contains {} candidate records. Skipping initial seeding.",
                    candidateRepository.count());
        }
    }
}
