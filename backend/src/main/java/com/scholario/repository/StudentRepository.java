package com.scholario.repository;

import com.scholario.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByAdmissionNumber(String admissionNumber);
    boolean existsByAdmissionNumber(String admissionNumber);
    List<Student> findBySchoolIdAndDeletedFalseOrderByRollNumberAscFullNameAsc(Long schoolId);
    List<Student> findBySchoolIdAndCurrentClassIdAndCurrentSectionIdAndDeletedFalseOrderByRollNumberAsc(Long schoolId, Long classId, Long sectionId);
    long countBySchoolIdAndDeletedFalse(Long schoolId);
    long countByDeletedFalse();

    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId AND s.deleted = false " +
           "AND (:classId IS NULL OR s.currentClassId = :classId) " +
           "AND (:sectionId IS NULL OR s.currentSectionId = :sectionId) " +
           "AND (:q IS NULL OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "     OR LOWER(s.admissionNumber) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "     OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Student> searchStudents(@Param("schoolId") Long schoolId, @Param("classId") Long classId,
                                 @Param("sectionId") Long sectionId, @Param("q") String q, Pageable pageable);
}
