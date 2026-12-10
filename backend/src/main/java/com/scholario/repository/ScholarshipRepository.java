package com.scholario.repository;

import com.scholario.entity.Scholarship;
import java.util.List;

public interface ScholarshipRepository extends SchoolScopedRepository<Scholarship, Long> {
    List<Scholarship> findBySchoolIdAndActiveTrue(Long schoolId);
}
