package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryAndTransportServiceTest {

    @Mock private BookCategoryRepository bcRepo;
    @Mock private LibraryBookRepository bookRepo;
    @Mock private BookIssueRepository issueRepo;
    @Mock private BookReservationRepository resRepo;
    @Mock private UserRepository userRepo;
    @Mock private SystemSettingRepository settingRepo;
    @Mock private TenantAccessHelper libTenant;

    @InjectMocks
    private LibraryServiceImpl libraryService;

    @Mock private TransportVehicleRepository vehicleRepo;
    @Mock private DriverRepository driverRepo;
    @Mock private TransportRouteRepository routeRepo;
    @Mock private RouteStopRepository stopRepo;
    @Mock private StudentTransportRepository stTransRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private TenantAccessHelper transTenant;

    @InjectMocks
    private TransportServiceImpl transportService;

    @Test
    void preventsIssuingOutOfStockBookAndCalculatesOverdueFineOnReturn() {
        LibraryBook outOfStock = LibraryBook.builder().id(1L).schoolId(1L).title("Algorithms").totalCopies(2).availableCopies(0).build();
        when(bookRepo.findById(1L)).thenReturn(Optional.of(outOfStock));
        assertThrows(AppException.class, () -> libraryService.issueBook(1L, 5L, 14));

        LibraryBook available = LibraryBook.builder().id(2L).schoolId(1L).title("Physics").totalCopies(3).availableCopies(1).build();
        BookIssue issue = BookIssue.builder().id(10L).schoolId(1L).bookId(2L)
                .issueDate(LocalDate.now().minusDays(20)).dueDate(LocalDate.now().minusDays(3)).status("ISSUED").build();
        when(issueRepo.findById(10L)).thenReturn(Optional.of(issue));
        when(settingRepo.findBySchoolIdAndSettingKey(1L, "LIBRARY_FINE_PER_DAY")).thenReturn(Optional.empty());
        when(bookRepo.findById(2L)).thenReturn(Optional.of(available));
        when(issueRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        BookIssue returned = libraryService.returnBook(10L, "GOOD");
        assertEquals("RETURNED", returned.getStatus());
        assertEquals(0, BigDecimal.valueOf(15).compareTo(returned.getOverdueFine()));
        assertEquals(2, available.getAvailableCopies());
    }

    @Test
    void enforcesVehicleSeatingCapacityOnRouteAllocation() {
        when(studentRepo.findById(1L)).thenReturn(Optional.of(Student.builder().id(1L).schoolId(1L).build()));
        when(routeRepo.findById(3L)).thenReturn(Optional.of(TransportRoute.builder().id(3L).schoolId(1L).routeCode("RT-01").vehicleId(7L).build()));
        when(vehicleRepo.findById(7L)).thenReturn(Optional.of(TransportVehicle.builder().id(7L).capacity(30).build()));
        when(stTransRepo.countByRouteIdAndStatus(3L, "ACTIVE")).thenReturn(30L);

        assertThrows(AppException.class, () -> transportService.allocateTransport(1L, 3L, 2L));
    }
}
