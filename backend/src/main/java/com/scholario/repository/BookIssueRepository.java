package com.scholario.repository;

import com.scholario.entity.BookIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookIssueRepository extends JpaRepository<BookIssue, Long> {
    List<BookIssue> findBySchoolIdOrderByIssueDateDesc(Long schoolId);
    List<BookIssue> findByBorrowerUserIdOrderByIssueDateDesc(Long borrowerUserId);
}
