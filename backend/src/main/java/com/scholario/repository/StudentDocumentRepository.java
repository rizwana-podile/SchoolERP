package com.scholario.repository;

import com.scholario.entity.StudentDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentDocumentRepository extends JpaRepository<StudentDocument, Long> {
    List<StudentDocument> findByStudentId(Long studentId);
}
