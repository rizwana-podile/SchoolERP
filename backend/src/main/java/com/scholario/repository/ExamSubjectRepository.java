package com.scholario.repository;

import com.scholario.entity.ExamSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamSubjectRepository extends JpaRepository<ExamSubject, Long> {
    List<ExamSubject> findByExaminationId(Long examinationId);
    Optional<ExamSubject> findByExaminationIdAndClassRoomIdAndSubjectId(Long examinationId, Long classRoomId, Long subjectId);
}
