package com.edu.ifal.cultmatch.repository;

import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class FundingCallSpecifications {

    private FundingCallSpecifications() {
    }

    public static Specification<FundingCall> withActiveFilters(
            FundingSphere sphere,
            String city,
            String artisticArea,
            FundingCallStatus status,
            LocalDate today) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (today != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("registrationDeadline"), today));
            }
            if (sphere != null) {
                predicates.add(cb.equal(root.get("sphere"), sphere));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("city")),
                        city.trim().toLowerCase()));
            }
            if (artisticArea != null && !artisticArea.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("artisticArea")),
                        "%" + artisticArea.trim().toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
