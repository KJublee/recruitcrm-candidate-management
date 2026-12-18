package com.recruitcrm.demo.dto;

import com.recruitcrm.demo.model.CandidateStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Schema(description = "Request payload for creating or updating a candidate")
public class CandidateRequestDTO {

    @NotBlank(message = "First name is required and cannot be blank")
    @Size(min = 1, max = 60, message = "First name must be between 1 and 60 characters")
    @Schema(description = "Candidate's first name", example = "Alice")
    private String firstName;

    @NotBlank(message = "Last name is required and cannot be blank")
    @Size(min = 1, max = 60, message = "Last name must be between 1 and 60 characters")
    @Schema(description = "Candidate's last name", example = "Smith")
    private String lastName;

    @NotBlank(message = "Email address is required")
    @Email(message = "Email must be a valid email address format")
    @Schema(description = "Unique email address", example = "alice.smith@example.com")
    private String email;

    @Pattern(regexp = "^$|^[+]*[(]?[0-9]{1,4}[)]?[-\\s./0-9]{7,15}$", message = "Phone number must be a valid international or domestic format")
    @Schema(description = "Contact phone number", example = "+1-555-019-2834")
    private String phone;

    @Size(max = 100, message = "Current title must not exceed 100 characters")
    @Schema(description = "Current job title / designation", example = "Senior Full Stack Java Engineer")
    private String currentTitle;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    @Schema(description = "Total years of professional experience", example = "6")
    private Integer yearsOfExperience;

    @Schema(description = "Candidate recruitment lifecycle status", example = "SCREENING")
    private CandidateStatus status;

    @Schema(description = "Set of technical and functional skills", example = "[\"Java\", \"Spring Boot\", \"Docker\", \"SQL\"]")
    private Set<String> skills = new HashSet<>();

    @Size(max = 100, message = "Location must not exceed 100 characters")
    @Schema(description = "Candidate geographical location / city", example = "San Francisco, CA")
    private String location;

    @DecimalMin(value = "0.0", inclusive = true, message = "Expected salary must be greater than or equal to 0")
    @Schema(description = "Expected annual compensation in USD", example = "135000.00")
    private BigDecimal expectedSalary;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    @Schema(description = "Recruiter notes or summary", example = "Strong background in distributed microservices and cloud deployments.")
    private String notes;

    public CandidateRequestDTO() {
    }

    public CandidateRequestDTO(String firstName, String lastName, String email, String phone,
                               String currentTitle, Integer yearsOfExperience, CandidateStatus status,
                               Set<String> skills, String location, BigDecimal expectedSalary, String notes) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.currentTitle = currentTitle;
        this.yearsOfExperience = yearsOfExperience;
        this.status = status;
        this.skills = skills != null ? skills : new HashSet<>();
        this.location = location;
        this.expectedSalary = expectedSalary;
        this.notes = notes;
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
        this.skills = skills != null ? skills : new HashSet<>();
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
}
