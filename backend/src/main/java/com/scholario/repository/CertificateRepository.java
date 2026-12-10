package com.scholario.repository;

import com.scholario.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findBySchoolIdOrderByIssuedDateDesc(Long schoolId);
    List<Certificate> findByStudentIdOrderByIssuedDateDesc(Long studentId);
}
