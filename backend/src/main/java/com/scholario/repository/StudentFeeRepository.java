package com.scholario.repository;

import com.scholario.entity.StudentFee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    List<StudentFee> findByStudentId(Long studentId);
    List<StudentFee> findBySchoolId(Long schoolId);
}
