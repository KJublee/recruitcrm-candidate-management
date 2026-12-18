package com.recruitcrm.demo.dto;

import com.recruitcrm.demo.model.Candidate;
import com.recruitcrm.demo.model.CandidateStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Schema(description = "Response representation of a candidate")
public class CandidateResponseDTO {

    @Schema(description = "Unique database ID of the candidate", example = "1")
    private Long id;

    @Schema(description = "First name", example = "Alice")
    private String firstName;

    @Schema(description = "Last name", example = "Smith")
    private String lastName;

    @Schema(description = "Full name", example = "Alice Smith")
    private String fullName;

    @Schema(description = "Email address", example = "alice.smith@example.com")
    private String email;

    @Schema(description = "Phone number", example = "+1-555-019-2834")
    private String phone;

    @Schema(description = "Current job title", example = "Senior Full Stack Java Engineer")
    private String currentTitle;

    @Schema(description = "Years of experience", example = "6")
    private Integer yearsOfExperience;

    @Schema(description = "Recruitment status", example = "SCREENING")
    private CandidateStatus status;

    @Schema(description = "Technical and domain skills")
    private Set<String> skills = new HashSet<>();

    @Schema(description = "Candidate location", example = "San Francisco, CA")
    private String location;

    @Schema(description = "Expected salary in USD", example = "135000.00")
    private BigDecimal expectedSalary;

    @Schema(description = "Recruiter notes", example = "Strong background in distributed microservices.")
    private String notes;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

    public CandidateResponseDTO() {
    }

    public static CandidateResponseDTO fromEntity(Candidate candidate) {
        if (candidate == null) {
            return null;
        }
        CandidateResponseDTO dto = new CandidateResponseDTO();
        dto.setId(candidate.getId());
        dto.setFirstName(candidate.getFirstName());
        dto.setLastName(candidate.getLastName());
        dto.setFullName(candidate.getFirstName() + " " + candidate.getLastName());
        dto.setEmail(candidate.getEmail());
        dto.setPhone(candidate.getPhone());
        dto.setCurrentTitle(candidate.getCurrentTitle());
        dto.setYearsOfExperience(candidate.getYearsOfExperience());
        dto.setStatus(candidate.getStatus());
        dto.setSkills(candidate.getSkills() != null ? new HashSet<>(candidate.getSkills()) : new HashSet<>());
        dto.setLocation(candidate.getLocation());
        dto.setExpectedSalary(candidate.getExpectedSalary());
        dto.setNotes(candidate.getNotes());
        dto.setCreatedAt(candidate.getCreatedAt());
        dto.setUpdatedAt(candidate.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCurrentTitle() {
        return currentTitle;
    }

    public void setCurrentTitle(String currentTitle) {
        this.currentTitle = currentTitle;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public CandidateStatus getStatus() {
        return status;
    }

    public void setStatus(CandidateStatus status) {
        this.status = status;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public void setSkills(Set<String> skills) {
        this.skills = skills;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getExpectedSalary() {
        return expectedSalary;
    }

    public void setExpectedSalary(BigDecimal expectedSalary) {
        this.expectedSalary = expectedSalary;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
