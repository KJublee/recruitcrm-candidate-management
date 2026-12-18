package com.recruitcrm.demo.repository;

import com.recruitcrm.demo.dto.CandidateFilterCriteria;
import com.recruitcrm.demo.model.Candidate;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class CandidateSpecification {

    public static Specification<Candidate> withCriteria(CandidateFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria == null) {
                return cb.conjunction();
            }

            // Keyword search across firstName, lastName, email, currentTitle, or skills
            if (criteria.getSearch() != null && !criteria.getSearch().trim().isEmpty()) {
                String searchPattern = "%" + criteria.getSearch().trim().toLowerCase() + "%";
                Join<Candidate, String> skillsJoin = root.join("skills", JoinType.LEFT);

                Predicate firstNameMatch = cb.like(cb.lower(root.get("firstName")), searchPattern);
                Predicate lastNameMatch = cb.like(cb.lower(root.get("lastName")), searchPattern);
                Predicate emailMatch = cb.like(cb.lower(root.get("email")), searchPattern);
                Predicate titleMatch = cb.like(cb.lower(root.get("currentTitle")), searchPattern);
                Predicate skillMatch = cb.like(cb.lower(skillsJoin), searchPattern);

                predicates.add(cb.or(firstNameMatch, lastNameMatch, emailMatch, titleMatch, skillMatch));
                if (query != null) {
                    query.distinct(true);
                }
            }

            // Filter by Status
            if (criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }

            // Filter by Minimum Experience
            if (criteria.getMinExperience() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("yearsOfExperience"), criteria.getMinExperience()));
            }

            // Filter by Maximum Experience
            if (criteria.getMaxExperience() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("yearsOfExperience"), criteria.getMaxExperience()));
            }

            // Filter by Specific Skill
            if (criteria.getSkill() != null && !criteria.getSkill().trim().isEmpty()) {
                Join<Candidate, String> skillsJoin = root.join("skills", JoinType.LEFT);
                String skillPattern = "%" + criteria.getSkill().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(skillsJoin), skillPattern));
                if (query != null) {
                    query.distinct(true);
                }
            }

            // Filter by Location
            if (criteria.getLocation() != null && !criteria.getLocation().trim().isEmpty()) {
                String locationPattern = "%" + criteria.getLocation().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), locationPattern));
            }

            // Filter by Salary range
            if (criteria.getMinSalary() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("expectedSalary"), criteria.getMinSalary()));
            }

            if (criteria.getMaxSalary() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("expectedSalary"), criteria.getMaxSalary()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
