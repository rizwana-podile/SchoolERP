package com.scholario.repository;

import com.scholario.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MarksRepository extends JpaRepository<Marks, Long> {
    List<Marks> findByExaminationId(Long examinationId);
    List<Marks> findByExaminationIdAndStudentId(Long examinationId, Long studentId);
    List<Marks> findByStudentId(Long studentId);
    Optional<Marks> findByExaminationIdAndStudentIdAndSubjectId(Long examinationId, Long studentId, Long subjectId);
}
