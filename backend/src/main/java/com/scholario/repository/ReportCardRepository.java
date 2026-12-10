package com.scholario.repository;

import com.scholario.entity.ReportCard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReportCardRepository extends JpaRepository<ReportCard, Long> {
    List<ReportCard> findByExaminationIdOrderByPercentageDesc(Long examinationId);
    List<ReportCard> findByStudentIdOrderByGeneratedAtDesc(Long studentId);
    Optional<ReportCard> findByExaminationIdAndStudentId(Long examinationId, Long studentId);
}
