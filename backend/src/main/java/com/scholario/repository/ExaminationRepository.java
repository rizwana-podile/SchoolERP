package com.scholario.repository;

import com.scholario.entity.Examination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExaminationRepository extends JpaRepository<Examination, Long> {
    List<Examination> findBySchoolIdOrderByStartDateDesc(Long schoolId);
}
