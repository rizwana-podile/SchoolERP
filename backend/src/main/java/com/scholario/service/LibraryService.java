package com.scholario.service;

import com.scholario.entity.*;

import java.util.List;

public interface LibraryService {
    List<BookCategory> listBookCategories();
    BookCategory createBookCategory(BookCategory bc);
    List<LibraryBook> listBooks();
    LibraryBook createBook(LibraryBook book);
    List<BookIssue> listBookIssues();
    BookIssue issueBook(Long bookId, Long borrowerUserId, int days);
    BookIssue returnBook(Long issueId, String conditionNote);
    BookIssue renewBook(Long issueId, int extraDays);
    List<BookReservation> listReservations();
    BookReservation reserveBook(Long bookId);
}
