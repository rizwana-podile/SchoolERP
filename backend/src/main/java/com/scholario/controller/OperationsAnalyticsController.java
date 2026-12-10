package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperationsAnalyticsController {

    private final TransportService transportService;
    private final HrPayrollService hrPayrollService;
    private final HostelService hostelService;
    private final InventoryService inventoryService;
    private final NotificationEventService notificationEventService;
    private final AnalyticsReportService analyticsReportService;

    @GetMapping("/transport/vehicles") public ApiResponse<List<TransportVehicle>> vehicles() { return ApiResponse.ok(transportService.listVehicles()); }
    @PostMapping("/transport/vehicles") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<TransportVehicle> createVehicle(@RequestBody TransportVehicle v) { return ApiResponse.ok(transportService.createVehicle(v)); }

    @GetMapping("/transport/drivers") public ApiResponse<List<Driver>> drivers() { return ApiResponse.ok(transportService.listDrivers()); }
    @PostMapping("/transport/drivers") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<Driver> createDriver(@RequestBody Driver d) { return ApiResponse.ok(transportService.createDriver(d)); }

    @GetMapping("/transport/routes") public ApiResponse<List<TransportRoute>> routes() { return ApiResponse.ok(transportService.listRoutes()); }
    @PostMapping("/transport/routes") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<TransportRoute> createRoute(@RequestBody TransportRoute r) { return ApiResponse.ok(transportService.createRoute(r)); }

    @GetMapping("/transport/routes/{routeId}/stops") public ApiResponse<List<RouteStop>> stops(@PathVariable Long routeId) { return ApiResponse.ok(transportService.listStops(routeId)); }
    @PostMapping("/transport/stops") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<RouteStop> addStop(@RequestBody RouteStop rs) { return ApiResponse.ok(transportService.addStop(rs)); }

    @GetMapping("/transport/allocations") public ApiResponse<List<StudentTransport>> transportAllocs() { return ApiResponse.ok(transportService.listTransportAllocations()); }
    @PostMapping("/transport/allocate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<StudentTransport> allocateTransport(@RequestBody Map<String, Long> body) {
        return ApiResponse.ok(transportService.allocateTransport(body.get("studentId"), body.get("routeId"), body.get("stopId")));
    }

    @GetMapping("/transport/telemetry") public ApiResponse<Map<String, Object>> telemetry() { return ApiResponse.ok(transportService.transportTelemetry()); }

    @GetMapping("/hr/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<List<Employee>> employees() { return ApiResponse.ok(hrPayrollService.listEmployees()); }

    @PostMapping("/hr/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<Employee> createEmp(@RequestBody Employee e) { return ApiResponse.ok(hrPayrollService.createEmployee(e)); }

    @GetMapping("/hr/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<List<EmployeeAttendance>> empAtt(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(hrPayrollService.listEmployeeAttendance(date));
    }

    @PostMapping("/hr/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<EmployeeAttendance> markEmpAtt(@RequestBody EmployeeAttendance ea) { return ApiResponse.ok(hrPayrollService.markEmployeeAttendance(ea)); }

    @GetMapping("/hr/leaves") public ApiResponse<List<LeaveRequest>> leaves() { return ApiResponse.ok(hrPayrollService.listLeaves()); }
    @PostMapping("/hr/leaves") public ApiResponse<LeaveRequest> requestLeave(@RequestBody LeaveRequest lr) { return ApiResponse.ok(hrPayrollService.requestLeave(lr)); }
    @PatchMapping("/hr/leaves/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<LeaveRequest> approveLeave(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(hrPayrollService.approveLeave(id, body.getOrDefault("status", "APPROVED")));
    }

    @GetMapping("/hr/salary-structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<List<SalaryStructure>> salaryStructures() { return ApiResponse.ok(hrPayrollService.listSalaryStructures()); }

    @PostMapping("/hr/salary-structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<SalaryStructure> upsertSalary(@RequestBody SalaryStructure ss) { return ApiResponse.ok(hrPayrollService.upsertSalaryStructure(ss)); }

    @GetMapping("/payroll")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER','TEACHER')")
    public ApiResponse<List<Payroll>> payrolls() { return ApiResponse.ok(hrPayrollService.listPayrolls()); }

    @PostMapping("/payroll/process")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<Payroll> processPayroll(@Valid @RequestBody PayrollProcessRequest req) {
        return ApiResponse.ok("Payroll processed", hrPayrollService.processPayroll(req));
    }

    @PatchMapping("/payroll/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<Payroll> approvePayroll(@PathVariable Long id) { return ApiResponse.ok(hrPayrollService.approvePayroll(id)); }

    @GetMapping("/payroll/{id}/payslip/pdf")
    public ResponseEntity<byte[]> payslipPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=payslip-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(hrPayrollService.payslipPdf(id));
    }

    @GetMapping("/hostel/buildings") public ApiResponse<List<Hostel>> hostels() { return ApiResponse.ok(hostelService.listHostels()); }
    @PostMapping("/hostel/buildings") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<Hostel> createHostel(@RequestBody Hostel h) { return ApiResponse.ok(hostelService.createHostel(h)); }

    @GetMapping("/hostel/rooms") public ApiResponse<List<HostelRoom>> rooms(@RequestParam(required = false) Long hostelId) {
        return ApiResponse.ok(hostelService.listHostelRooms(hostelId));
    }
    @PostMapping("/hostel/rooms") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<HostelRoom> createRoom(@RequestBody HostelRoom r) { return ApiResponse.ok(hostelService.createHostelRoom(r)); }

    @GetMapping("/hostel/allocations") public ApiResponse<List<RoomAllocation>> roomAllocs() { return ApiResponse.ok(hostelService.listRoomAllocations()); }
    @PostMapping("/hostel/allocate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<RoomAllocation> allocRoom(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(hostelService.allocateRoom(
                Long.valueOf(body.get("roomId").toString()),
                Long.valueOf(body.get("studentId").toString()),
                body.get("bedNumber") != null ? body.get("bedNumber").toString() : null));
    }
    @PatchMapping("/hostel/allocations/{id}/vacate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<RoomAllocation> vacate(@PathVariable Long id) { return ApiResponse.ok(hostelService.vacateRoom(id)); }

    @GetMapping("/hostel/attendance") public ApiResponse<List<HostelAttendance>> hostelAtt(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(hostelService.listHostelAttendance(date));
    }
    @PostMapping("/hostel/attendance") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<HostelAttendance> markHostelAtt(@RequestBody HostelAttendance ha) { return ApiResponse.ok(hostelService.markHostelAttendance(ha)); }

    @GetMapping("/hostel/complaints") public ApiResponse<List<HostelComplaint>> complaints() { return ApiResponse.ok(hostelService.listHostelComplaints()); }
    @PostMapping("/hostel/complaints") public ApiResponse<HostelComplaint> createComplaint(@RequestBody HostelComplaint hc) { return ApiResponse.ok(hostelService.createHostelComplaint(hc)); }
    @PatchMapping("/hostel/complaints/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<HostelComplaint> resolveComplaint(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(hostelService.resolveHostelComplaint(id, body.getOrDefault("status", "RESOLVED"), body.get("resolutionNotes")));
    }

    @GetMapping("/inventory/suppliers") public ApiResponse<List<Supplier>> suppliers() { return ApiResponse.ok(inventoryService.listSuppliers()); }
    @PostMapping("/inventory/suppliers") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Supplier> createSupplier(@RequestBody Supplier s) { return ApiResponse.ok(inventoryService.createSupplier(s)); }

    @GetMapping("/inventory/items") public ApiResponse<List<InventoryItem>> invItems() { return ApiResponse.ok(inventoryService.listInventoryItems()); }
    @PostMapping("/inventory/items") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<InventoryItem> createInvItem(@RequestBody InventoryItem item) { return ApiResponse.ok(inventoryService.createInventoryItem(item)); }
    @PatchMapping("/inventory/items/{id}/stock") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<InventoryItem> adjustStock(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return ApiResponse.ok(inventoryService.adjustInventoryStock(id, body.getOrDefault("delta", 0)));
    }

    @GetMapping("/inventory/purchase-orders") public ApiResponse<List<PurchaseOrder>> pos() { return ApiResponse.ok(inventoryService.listPurchaseOrders()); }
    @PostMapping("/inventory/purchase-orders") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<PurchaseOrder> createPo(@RequestBody PurchaseOrder po) { return ApiResponse.ok(inventoryService.createPurchaseOrder(po)); }
    @PatchMapping("/inventory/purchase-orders/{id}/receive") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<PurchaseOrder> receivePo(@PathVariable Long id) { return ApiResponse.ok(inventoryService.receivePurchaseOrder(id)); }

    @GetMapping("/inventory/assets") public ApiResponse<List<Asset>> assets() { return ApiResponse.ok(inventoryService.listAssets()); }
    @PostMapping("/inventory/assets") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Asset> createAsset(@RequestBody Asset a) { return ApiResponse.ok(inventoryService.createAsset(a)); }

    @GetMapping("/events") public ApiResponse<List<SchoolEvent>> events() { return ApiResponse.ok(notificationEventService.listEvents()); }
    @PostMapping("/events") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<SchoolEvent> createEvent(@RequestBody SchoolEvent e) { return ApiResponse.ok(notificationEventService.createEvent(e)); }

    @GetMapping("/notifications") public ApiResponse<List<Notification>> notifications() { return ApiResponse.ok(notificationEventService.listNotifications()); }
    @PostMapping("/notifications") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER','RECEPTIONIST')")
    public ApiResponse<Notification> sendNotification(@RequestBody Notification n) { return ApiResponse.ok(notificationEventService.sendNotification(n)); }
    @PatchMapping("/notifications/{id}/read") public ApiResponse<Void> readNotif(@PathVariable Long id) {
        notificationEventService.markNotificationRead(id); return ApiResponse.ok("Marked read", null);
    }
    @GetMapping("/notifications/preferences") public ApiResponse<NotificationPreference> getPref() { return ApiResponse.ok(notificationEventService.getNotificationPreference()); }
    @PutMapping("/notifications/preferences") public ApiResponse<NotificationPreference> updPref(@RequestBody NotificationPreference p) {
        return ApiResponse.ok(notificationEventService.updateNotificationPreference(p));
    }

    @GetMapping("/communications") public ApiResponse<List<SupportTicket>> comms() { return ApiResponse.ok(notificationEventService.listCommunications()); }
    @PostMapping("/communications") public ApiResponse<SupportTicket> createComm(@RequestBody SupportTicket t) { return ApiResponse.ok(notificationEventService.createCommunication(t)); }
    @PatchMapping("/communications/{id}/reply")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER','RECEPTIONIST')")
    public ApiResponse<SupportTicket> replyComm(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(notificationEventService.replyCommunication(id, body.get("replyText"), body.get("status")));
    }

    @GetMapping("/certificates") public ApiResponse<List<Certificate>> certs() { return ApiResponse.ok(notificationEventService.listCertificates()); }
    @PostMapping("/certificates") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Certificate> issueCert(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(notificationEventService.issueCertificate(
                Long.valueOf(body.get("studentId").toString()),
                String.valueOf(body.get("certificateType")),
                body.get("purpose") != null ? body.get("purpose").toString() : "Official Use"));
    }
    @GetMapping("/certificates/{id}/pdf")
    public ResponseEntity<byte[]> certPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(notificationEventService.certificatePdf(id));
    }

    @GetMapping("/analytics/dashboard")
    public ApiResponse<DashboardSummary> dashboard(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(analyticsReportService.dashboardSummary(schoolId));
    }

    @GetMapping("/reports/export")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','ACCOUNTANT','HR_MANAGER','LIBRARIAN','TRANSPORT_MANAGER','HOSTEL_WARDEN')")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam(defaultValue = "students") String type,
            @RequestParam(defaultValue = "pdf") String format) {
        byte[] bytes = analyticsReportService.exportReport(type, format);
        String ext = format.equalsIgnoreCase("xlsx") || format.equalsIgnoreCase("excel") ? "xlsx"
                : format.equalsIgnoreCase("csv") ? "csv" : "pdf";
        MediaType mt = ext.equals("pdf") ? MediaType.APPLICATION_PDF
                : ext.equals("csv") ? MediaType.TEXT_PLAIN
                : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=scholario-" + type + "." + ext)
                .contentType(mt)
                .body(bytes);
    }
}
