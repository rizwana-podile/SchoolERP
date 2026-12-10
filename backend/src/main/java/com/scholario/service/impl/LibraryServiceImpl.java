package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibraryServiceImpl implements LibraryService {

    private final BookCategoryRepository bcRepo;
    private final LibraryBookRepository bookRepo;
    private final BookIssueRepository issueRepo;
    private final BookReservationRepository resRepo;
    private final UserRepository userRepo;
    private final SystemSettingRepository settingRepo;
    private final TenantAccessHelper tenant;

    @Override public List<BookCategory> listBookCategories() { return bcRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public BookCategory createBookCategory(BookCategory bc) { bc.setSchoolId(tenant.current().getSchoolId()); return bcRepo.save(bc); }

    @Override public List<LibraryBook> listBooks() { return bookRepo.findBySchoolIdOrderByTitleAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public LibraryBook createBook(LibraryBook book) {
        Long sid = tenant.current().getSchoolId();
        if (bookRepo.existsBySchoolIdAndIsbn(sid, book.getIsbn().trim())) throw AppException.conflict("ISBN already exists");
        book.setSchoolId(sid);
        book.setAvailableCopies(book.getTotalCopies());
        book.setStatus(book.getAvailableCopies() > 0 ? "AVAILABLE" : "OUT_OF_STOCK");
        return bookRepo.save(book);
    }

    @Override
    public List<BookIssue> listBookIssues() {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode()) || "TEACHER".equals(p.getRoleCode())) {
            return issueRepo.findByBorrowerUserIdOrderByIssueDateDesc(p.getId());
        }
        return issueRepo.findBySchoolIdOrderByIssueDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public BookIssue issueBook(Long bookId, Long borrowerUserId, int days) {
        LibraryBook book = bookRepo.findById(bookId).orElseThrow(() -> AppException.notFound("Book not found"));
        tenant.assertSchoolMatch(book.getSchoolId());
        if (book.getAvailableCopies() <= 0) {
            throw AppException.conflict("No copies available to issue for book: " + book.getTitle());
        }
        User borrower = userRepo.findById(borrowerUserId).orElseThrow(() -> AppException.notFound("Borrower user not found"));
        tenant.assertSchoolMatch(borrower.getSchoolId());
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setStatus(book.getAvailableCopies() > 0 ? "AVAILABLE" : "OUT_OF_STOCK");
        bookRepo.save(book);
        return issueRepo.save(BookIssue.builder()
                .schoolId(book.getSchoolId()).bookId(bookId).borrowerUserId(borrower.getId())
                .borrowerName(borrower.getFullName()).borrowerRole(borrower.getPrimaryRoleCode())
                .issueDate(LocalDate.now()).dueDate(LocalDate.now().plusDays(days > 0 ? days : 14))
                .status("ISSUED").build());
    }

    @Override
    @Transactional
    public BookIssue returnBook(Long issueId, String conditionNote) {
        BookIssue issue = issueRepo.findById(issueId).orElseThrow(() -> AppException.notFound("Issue record not found"));
        tenant.assertSchoolMatch(issue.getSchoolId());
        if ("RETURNED".equalsIgnoreCase(issue.getStatus())) throw AppException.conflict("Book already returned");
        LocalDate today = LocalDate.now();
        issue.setReturnDate(today);
        long lateDays = ChronoUnit.DAYS.between(issue.getDueDate(), today);
        BigDecimal rate = settingRepo.findBySchoolIdAndSettingKey(issue.getSchoolId(), "LIBRARY_FINE_PER_DAY")
                .map(s -> new BigDecimal(s.getSettingValue())).orElse(BigDecimal.valueOf(5));
        issue.setOverdueFine(lateDays > 0 ? rate.multiply(BigDecimal.valueOf(lateDays)) : BigDecimal.ZERO);
        issue.setConditionNote(conditionNote);
        boolean lostOrDamaged = conditionNote != null && (conditionNote.toUpperCase().contains("LOST") || conditionNote.toUpperCase().contains("DAMAGED"));
        issue.setStatus(lostOrDamaged ? conditionNote.toUpperCase() : "RETURNED");
        if (!lostOrDamaged) {
            LibraryBook book = bookRepo.findById(issue.getBookId()).orElseThrow();
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
            book.setStatus("AVAILABLE");
            bookRepo.save(book);
        }
        return issueRepo.save(issue);
    }

    @Override
    @Transactional
    public BookIssue renewBook(Long issueId, int extraDays) {
        BookIssue issue = issueRepo.findById(issueId).orElseThrow(() -> AppException.notFound("Issue record not found"));
        tenant.assertSchoolMatch(issue.getSchoolId());
        issue.setDueDate(issue.getDueDate().plusDays(extraDays > 0 ? extraDays : 7));
        issue.setStatus("RENEWED");
        return issueRepo.save(issue);
    }

    @Override public List<BookReservation> listReservations() { return resRepo.findBySchoolIdOrderByReservedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public BookReservation reserveBook(Long bookId) {
        LibraryBook book = bookRepo.findById(bookId).orElseThrow(() -> AppException.notFound("Book not found"));
        tenant.assertSchoolMatch(book.getSchoolId());
        return resRepo.save(BookReservation.builder().schoolId(book.getSchoolId()).bookId(bookId).userId(tenant.current().getId()).status("ACTIVE").build());
    }
}
