package com.scholario.repository;

import com.scholario.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findBySchoolIdOrderByNameAsc(Long schoolId);
}
