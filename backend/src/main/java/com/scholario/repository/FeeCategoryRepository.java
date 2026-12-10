package com.scholario.repository;

import com.scholario.entity.FeeCategory;
import java.util.List;
import java.util.Optional;

public interface FeeCategoryRepository extends SchoolScopedRepository<FeeCategory, Long> {
    List<FeeCategory> findBySchoolIdOrderByNameAsc(Long schoolId);
    Optional<FeeCategory> findBySchoolIdAndCode(Long schoolId, String code);
}
