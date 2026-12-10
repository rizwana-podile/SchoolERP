package com.scholario.repository;

import com.scholario.entity.FeeCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeeCategoryRepository extends JpaRepository<FeeCategory, Long> {
    List<FeeCategory> findBySchoolIdOrderByNameAsc(Long schoolId);
}
