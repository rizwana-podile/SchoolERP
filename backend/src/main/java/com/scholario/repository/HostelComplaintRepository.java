package com.scholario.repository;

import com.scholario.entity.HostelComplaint;
import java.util.List;

public interface HostelComplaintRepository extends SchoolScopedRepository<HostelComplaint, Long> {
    List<HostelComplaint> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    long countBySchoolIdAndStatus(Long schoolId, String status);
}
