package com.car.service.core.repository;

import com.car.service.core.model.Rental;
import com.car.service.core.model.RentalSearchParameters;
import com.car.service.core.model.Rental_;
import com.car.service.core.model.User_;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class RentalSpecificationBuilder {
    public Specification<Rental> build(RentalSearchParameters searchParameters) {
        Specification<Rental> specification = Specification.unrestricted();
        if (searchParameters.getIsActive() != null) {
            specification = specification.and(isActive(searchParameters.getIsActive()));
        }
        if (searchParameters.getUserId() != null) {
            specification = specification.and(hasUserId(searchParameters.getUserId()));
        }
        return specification;
    }

    private static Specification<Rental> hasUserId(Long userId) {
        return (root, cq, cb) -> cb.equal(root
                .get(Rental_.user)
                .get(User_.id), userId);
    }

    private static Specification<Rental> isActive(Boolean isActive) {
        return (root, cq, cb) -> isActive ? cb.isNull(root.get(Rental_.actualReturnDate))
                : cb.isNotNull(root.get(Rental_.actualReturnDate));
    }
}
