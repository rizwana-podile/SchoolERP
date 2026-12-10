package com.scholario.repository;

import com.scholario.entity.HostelComplaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HostelComplaintRepository extends JpaRepository<HostelComplaint, Long> {
    List<HostelComplaint> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
}
