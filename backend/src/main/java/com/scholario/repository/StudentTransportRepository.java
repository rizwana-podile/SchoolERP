package com.scholario.repository;

import com.scholario.entity.StudentTransport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTransportRepository extends JpaRepository<StudentTransport, Long> {
    List<StudentTransport> findBySchoolId(Long schoolId);
    List<StudentTransport> findByRouteIdAndStatus(Long routeId, String status);
    Optional<StudentTransport> findByStudentId(Long studentId);
    long countByRouteIdAndStatus(Long routeId, String status);
}
