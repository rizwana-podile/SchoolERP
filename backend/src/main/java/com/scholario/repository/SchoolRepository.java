package com.scholario.repository;

import com.scholario.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SchoolRepository extends JpaRepository<School, Long> {
    Optional<School> findByCode(String code);
    List<School> findByDeletedFalseOrderByIdAsc();
    long countByDeletedFalseAndStatus(String status);
}
