package com.scholario.repository;

import com.scholario.entity.Supplier;
import java.util.List;

public interface SupplierRepository extends SchoolScopedRepository<Supplier, Long> {
    List<Supplier> findBySchoolIdOrderByNameAsc(Long schoolId);
    List<Supplier> findBySchoolIdAndCategory(Long schoolId, String category);
}
