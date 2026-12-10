package com.scholario.repository;

import com.scholario.entity.SchoolExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SchoolExpenseRepository extends JpaRepository<SchoolExpense, Long> {
    List<SchoolExpense> findBySchoolIdOrderByExpenseDateDesc(Long schoolId);
}
