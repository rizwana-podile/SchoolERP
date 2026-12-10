package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.PayrollProcessRequest;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HrPayrollHostelInventoryServiceTest {

    @Mock private EmployeeRepository empRepo;
    @Mock private EmployeeAttendanceRepository empAttRepo;
    @Mock private LeaveRequestRepository leaveRepo;
    @Mock private SalaryStructureRepository ssRepo;
    @Mock private PayrollRepository payrollRepo;
    @Mock private PayslipRepository payslipRepo;
    @Mock private SchoolRepository schoolRepo;
    @Mock private TenantAccessHelper hrTenant;

    @InjectMocks
    private HrPayrollServiceImpl hrService;

    @Mock private HostelRepository hostelRepo;
    @Mock private HostelRoomRepository roomRepo;
    @Mock private RoomAllocationRepository allocRepo;
    @Mock private HostelAttendanceRepository hostelAttRepo;
    @Mock private HostelComplaintRepository complaintRepo;
    @Mock private StudentRepository stuRepo;
    @Mock private TenantAccessHelper hostelTenant;

    @InjectMocks
    private HostelServiceImpl hostelService;

    @Mock private SupplierRepository supplierRepo;
    @Mock private InventoryItemRepository invItemRepo;
    @Mock private PurchaseOrderRepository poRepo;
    @Mock private AssetRepository assetRepo;
    @Mock private TenantAccessHelper invTenant;

    @InjectMocks
    private InventoryServiceImpl invService;

    @Test
    void preventsDuplicatePayrollAndDeductsUnpaidLeaves() {
        Employee emp = Employee.builder().id(1L).schoolId(1L).employeeCode("EMP-01").fullName("Anita Roy").build();
        when(empRepo.findById(1L)).thenReturn(Optional.of(emp));
        when(payrollRepo.findByEmployeeIdAndPayMonthAndPayYear(1L, 6, 2026)).thenReturn(Optional.of(new Payroll()));

        assertThrows(AppException.class, () -> hrService.processPayroll(new PayrollProcessRequest(1L, 6, 2026, BigDecimal.ZERO)));

        when(payrollRepo.findByEmployeeIdAndPayMonthAndPayYear(1L, 7, 2026)).thenReturn(Optional.empty());
        SalaryStructure ss = SalaryStructure.builder().employeeId(1L)
                .basicSalary(BigDecimal.valueOf(30000)).hraAllowance(BigDecimal.valueOf(5000))
                .otherAllowances(BigDecimal.ZERO).pfDeduction(BigDecimal.valueOf(1500)).taxDeduction(BigDecimal.ZERO).build();
        when(ssRepo.findByEmployeeId(1L)).thenReturn(Optional.of(ss));
        when(leaveRepo.findByEmployeeIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(
                LeaveRequest.builder().employeeId(1L).leaveType("UNPAID").status("APPROVED")
                        .startDate(LocalDate.of(2026, 7, 10)).daysCount(2).build()
        ));
        when(payrollRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(payslipRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        Payroll res = hrService.processPayroll(new PayrollProcessRequest(1L, 7, 2026, BigDecimal.valueOf(1000)));
        assertEquals(0, BigDecimal.valueOf(2000).compareTo(res.getLeaveDeductions()));
        assertEquals(0, BigDecimal.valueOf(32500).compareTo(res.getNetSalary()));
    }

    @Test
    void enforcesHostelCapacityAndDuplicateRoomAllocation() {
        HostelRoom fullRoom = HostelRoom.builder().id(4L).schoolId(1L).roomNumber("104").capacity(2).occupiedCount(2).build();
        when(roomRepo.findById(4L)).thenReturn(Optional.of(fullRoom));
        when(stuRepo.findById(2L)).thenReturn(Optional.of(Student.builder().id(2L).schoolId(1L).build()));
        when(allocRepo.existsByStudentIdAndStatus(2L, "ACTIVE")).thenReturn(false);

        assertThrows(AppException.class, () -> hostelService.allocateRoom(4L, 2L, "BED-3"));
    }

    @Test
    void preventsNegativeInventoryAndIncrementsOnPurchaseOrderReceipt() {
        InventoryItem item = InventoryItem.builder().id(9L).schoolId(1L).quantity(3).build();
        when(invItemRepo.findById(9L)).thenReturn(Optional.of(item));
        assertThrows(AppException.class, () -> invService.adjustInventoryStock(9L, -5));

        PurchaseOrder po = PurchaseOrder.builder().id(12L).schoolId(1L).itemId(9L).quantity(10).status("ORDERED").build();
        when(poRepo.findById(12L)).thenReturn(Optional.of(po));
        when(poRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        PurchaseOrder received = invService.receivePurchaseOrder(12L);
        assertEquals("RECEIVED", received.getStatus());
        assertEquals(13, item.getQuantity());
    }
}
