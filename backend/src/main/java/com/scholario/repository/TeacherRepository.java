package com.scholario.repository;

import com.scholario.entity.Teacher;
import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends SchoolScopedRepository<Teacher, Long> {
    List<Teacher> findBySchoolIdOrderByFullNameAsc(Long schoolId);
    List<Teacher> findBySchoolIdAndDepartmentIdOrderByFullNameAsc(Long schoolId, Long departmentId);
    Optional<Teacher> findByUserId(Long userId);
    Optional<Teacher> findBySchoolIdAndEmployeeCode(Long schoolId, String employeeCode);
}
