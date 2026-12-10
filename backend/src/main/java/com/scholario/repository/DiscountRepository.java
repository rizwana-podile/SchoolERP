package com.scholario.repository;

import com.scholario.entity.Discount;
import java.util.List;

public interface DiscountRepository extends SchoolScopedRepository<Discount, Long> {
    List<Discount> findBySchoolIdAndActiveTrue(Long schoolId);
}
