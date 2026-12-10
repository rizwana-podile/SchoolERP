package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "book_issues")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BookIssue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "borrower_user_id", nullable = false)
    private Long borrowerUserId;

    @Column(name = "borrower_name", nullable = false, length = 120)
    private String borrowerName;

    @Column(name = "borrower_role", nullable = false, length = 30)
    private String borrowerRole;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Builder.Default @Column(name = "overdue_fine", nullable = false, precision = 10, scale = 2)
    private BigDecimal overdueFine = BigDecimal.ZERO;

    @Column(name = "condition_note", length = 120)
    private String conditionNote;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ISSUED";
}
