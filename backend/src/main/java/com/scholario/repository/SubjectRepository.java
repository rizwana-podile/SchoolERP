package com.scholario.repository;

import com.scholario.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findBySchoolIdOrderByNameAsc(Long schoolId);
    boolean existsBySchoolIdAndCode(Long schoolId, String code);
}
