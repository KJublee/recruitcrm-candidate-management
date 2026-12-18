package com.recruitcrm.demo.dto;

import com.recruitcrm.demo.model.CandidateStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Criteria for searching and filtering candidates across multiple dimensions")
public class CandidateFilterCriteria {

    @Schema(description = "Free-text keyword search across name, email, current title, and skills", example = "java")
    private String search;

    @Schema(description = "Filter by candidate recruitment status", example = "INTERVIEWING")
    private CandidateStatus status;

    @Schema(description = "Minimum years of professional experience", example = "3")
    private Integer minExperience;

    @Schema(description = "Maximum years of professional experience", example = "10")
    private Integer maxExperience;

    @Schema(description = "Filter by specific technical or functional skill", example = "Docker")
    private String skill;

    @Schema(description = "Filter by candidate location / city", example = "San Francisco")
    private String location;

    @Schema(description = "Minimum expected annual salary", example = "80000.00")
    private BigDecimal minSalary;

    @Schema(description = "Maximum expected annual salary", example = "160000.00")
    private BigDecimal maxSalary;

    public CandidateFilterCriteria() {
    }

    public CandidateFilterCriteria(String search, CandidateStatus status, Integer minExperience,
                                   Integer maxExperience, String skill, String location,
                                   BigDecimal minSalary, BigDecimal maxSalary) {
        this.search = search;
        this.status = status;
        this.minExperience = minExperience;
        this.maxExperience = maxExperience;
        this.skill = skill;
        this.location = location;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public CandidateStatus getStatus() {
        return status;
    }

    public void setStatus(CandidateStatus status) {
        this.status = status;
    }

    public Integer getMinExperience() {
        return minExperience;
    }

    public void setMinExperience(Integer minExperience) {
        this.minExperience = minExperience;
    }

    public Integer getMaxExperience() {
        return maxExperience;
    }

    public void setMaxExperience(Integer maxExperience) {
        this.maxExperience = maxExperience;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getMinSalary() {
        return minSalary;
    }

    public void setMinSalary(BigDecimal minSalary) {
        this.minSalary = minSalary;
    }

    public BigDecimal getMaxSalary() {
        return maxSalary;
    }

    public void setMaxSalary(BigDecimal maxSalary) {
        this.maxSalary = maxSalary;
    }
}
