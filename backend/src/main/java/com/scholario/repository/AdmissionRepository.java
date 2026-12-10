package com.scholario.repository;

import com.scholario.entity.Admission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    Page<Admission> findBySchoolIdOrderByCreatedAtDesc(Long schoolId, Pageable pageable);
    List<Admission> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    Optional<Admission> findByApplicationNumber(String applicationNumber);
    long countBySchoolIdAndStatusIn(Long schoolId, List<String> statuses);
    boolean existsBySchoolIdAndApplicantNameIgnoreCaseAndParentEmailIgnoreCase(Long schoolId, String applicantName, String parentEmail);
}
