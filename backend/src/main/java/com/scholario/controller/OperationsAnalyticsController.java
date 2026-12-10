package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.service.OperationsAnalyticsService;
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

    private final OperationsAnalyticsService service;

    // Transport
    @GetMapping("/transport/vehicles") public ApiResponse<List<TransportVehicle>> vehicles() { return ApiResponse.ok(service.listVehicles()); }
    @PostMapping("/transport/vehicles") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<TransportVehicle> createVehicle(@RequestBody TransportVehicle v) { return ApiResponse.ok(service.createVehicle(v)); }

    @GetMapping("/transport/drivers") public ApiResponse<List<Driver>> drivers() { return ApiResponse.ok(service.listDrivers()); }
    @PostMapping("/transport/drivers") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<Driver> createDriver(@RequestBody Driver d) { return ApiResponse.ok(service.createDriver(d)); }

    @GetMapping("/transport/routes") public ApiResponse<List<TransportRoute>> routes() { return ApiResponse.ok(service.listRoutes()); }
    @PostMapping("/transport/routes") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<TransportRoute> createRoute(@RequestBody TransportRoute r) { return ApiResponse.ok(service.createRoute(r)); }

    @GetMapping("/transport/routes/{routeId}/stops") public ApiResponse<List<RouteStop>> stops(@PathVariable Long routeId) { return ApiResponse.ok(service.listStops(routeId)); }
    @PostMapping("/transport/stops") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<RouteStop> addStop(@RequestBody RouteStop rs) { return ApiResponse.ok(service.addStop(rs)); }

    @GetMapping("/transport/allocations") public ApiResponse<List<StudentTransport>> transportAllocs() { return ApiResponse.ok(service.listTransportAllocations()); }
    @PostMapping("/transport/allocate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','TRANSPORT_MANAGER')")
    public ApiResponse<StudentTransport> allocateTransport(@RequestBody Map<String, Long> body) {
        return ApiResponse.ok(service.allocateTransport(body.get("studentId"), body.get("routeId"), body.get("stopId")));
    }

    @GetMapping("/transport/telemetry") public ApiResponse<Map<String, Object>> telemetry() { return ApiResponse.ok(service.transportTelemetry()); }

    // HR & Payroll
    @GetMapping("/hr/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<List<Employee>> employees() { return ApiResponse.ok(service.listEmployees()); }

    @PostMapping("/hr/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<Employee> createEmp(@RequestBody Employee e) { return ApiResponse.ok(service.createEmployee(e)); }

    @GetMapping("/hr/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<List<EmployeeAttendance>> empAtt(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(service.listEmployeeAttendance(date));
    }

    @PostMapping("/hr/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<EmployeeAttendance> markEmpAtt(@RequestBody EmployeeAttendance ea) { return ApiResponse.ok(service.markEmployeeAttendance(ea)); }

    @GetMapping("/hr/leaves") public ApiResponse<List<LeaveRequest>> leaves() { return ApiResponse.ok(service.listLeaves()); }
    @PostMapping("/hr/leaves") public ApiResponse<LeaveRequest> requestLeave(@RequestBody LeaveRequest lr) { return ApiResponse.ok(service.requestLeave(lr)); }
    @PatchMapping("/hr/leaves/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<LeaveRequest> approveLeave(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(service.approveLeave(id, body.getOrDefault("status", "APPROVED")));
    }

    @GetMapping("/hr/salary-structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<List<SalaryStructure>> salaryStructures() { return ApiResponse.ok(service.listSalaryStructures()); }

    @PostMapping("/hr/salary-structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<SalaryStructure> upsertSalary(@RequestBody SalaryStructure ss) { return ApiResponse.ok(service.upsertSalaryStructure(ss)); }

    @GetMapping("/payroll")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER','TEACHER')")
    public ApiResponse<List<Payroll>> payrolls() { return ApiResponse.ok(service.listPayrolls()); }

    @PostMapping("/payroll/process")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<Payroll> processPayroll(@Valid @RequestBody PayrollProcessRequest req) {
        return ApiResponse.ok("Payroll processed", service.processPayroll(req));
    }

    @PatchMapping("/payroll/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HR_MANAGER')")
    public ApiResponse<Payroll> approvePayroll(@PathVariable Long id) { return ApiResponse.ok(service.approvePayroll(id)); }

    @GetMapping("/payroll/{id}/payslip/pdf")
    public ResponseEntity<byte[]> payslipPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=payslip-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.payslipPdf(id));
    }

    // Hostel
    @GetMapping("/hostel/buildings") public ApiResponse<List<Hostel>> hostels() { return ApiResponse.ok(service.listHostels()); }
    @PostMapping("/hostel/buildings") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<Hostel> createHostel(@RequestBody Hostel h) { return ApiResponse.ok(service.createHostel(h)); }

    @GetMapping("/hostel/rooms") public ApiResponse<List<HostelRoom>> rooms(@RequestParam(required = false) Long hostelId) {
        return ApiResponse.ok(service.listHostelRooms(hostelId));
    }
    @PostMapping("/hostel/rooms") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<HostelRoom> createRoom(@RequestBody HostelRoom r) { return ApiResponse.ok(service.createHostelRoom(r)); }

    @GetMapping("/hostel/allocations") public ApiResponse<List<RoomAllocation>> roomAllocs() { return ApiResponse.ok(service.listRoomAllocations()); }
    @PostMapping("/hostel/allocate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<RoomAllocation> allocRoom(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.allocateRoom(
                Long.valueOf(body.get("roomId").toString()),
                Long.valueOf(body.get("studentId").toString()),
                body.get("bedNumber") != null ? body.get("bedNumber").toString() : null));
    }
    @PatchMapping("/hostel/allocations/{id}/vacate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<RoomAllocation> vacate(@PathVariable Long id) { return ApiResponse.ok(service.vacateRoom(id)); }

    @GetMapping("/hostel/attendance") public ApiResponse<List<HostelAttendance>> hostelAtt(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(service.listHostelAttendance(date));
    }
    @PostMapping("/hostel/attendance") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<HostelAttendance> markHostelAtt(@RequestBody HostelAttendance ha) { return ApiResponse.ok(service.markHostelAttendance(ha)); }

    @GetMapping("/hostel/complaints") public ApiResponse<List<HostelComplaint>> complaints() { return ApiResponse.ok(service.listHostelComplaints()); }
    @PostMapping("/hostel/complaints") public ApiResponse<HostelComplaint> createComplaint(@RequestBody HostelComplaint hc) { return ApiResponse.ok(service.createHostelComplaint(hc)); }
    @PatchMapping("/hostel/complaints/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','HOSTEL_WARDEN')")
    public ApiResponse<HostelComplaint> resolveComplaint(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(service.resolveHostelComplaint(id, body.getOrDefault("status", "RESOLVED"), body.get("resolutionNotes")));
    }

    // Inventory
    @GetMapping("/inventory/suppliers") public ApiResponse<List<Supplier>> suppliers() { return ApiResponse.ok(service.listSuppliers()); }
    @PostMapping("/inventory/suppliers") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Supplier> createSupplier(@RequestBody Supplier s) { return ApiResponse.ok(service.createSupplier(s)); }

    @GetMapping("/inventory/items") public ApiResponse<List<InventoryItem>> invItems() { return ApiResponse.ok(service.listInventoryItems()); }
    @PostMapping("/inventory/items") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<InventoryItem> createInvItem(@RequestBody InventoryItem item) { return ApiResponse.ok(service.createInventoryItem(item)); }
    @PatchMapping("/inventory/items/{id}/stock") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<InventoryItem> adjustStock(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return ApiResponse.ok(service.adjustInventoryStock(id, body.getOrDefault("delta", 0)));
    }

    @GetMapping("/inventory/purchase-orders") public ApiResponse<List<PurchaseOrder>> pos() { return ApiResponse.ok(service.listPurchaseOrders()); }
    @PostMapping("/inventory/purchase-orders") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<PurchaseOrder> createPo(@RequestBody PurchaseOrder po) { return ApiResponse.ok(service.createPurchaseOrder(po)); }
    @PatchMapping("/inventory/purchase-orders/{id}/receive") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<PurchaseOrder> receivePo(@PathVariable Long id) { return ApiResponse.ok(service.receivePurchaseOrder(id)); }

    @GetMapping("/inventory/assets") public ApiResponse<List<Asset>> assets() { return ApiResponse.ok(service.listAssets()); }
    @PostMapping("/inventory/assets") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Asset> createAsset(@RequestBody Asset a) { return ApiResponse.ok(service.createAsset(a)); }

    // Events, Notifications, Comms, Certificates, Analytics, Reports
    @GetMapping("/events") public ApiResponse<List<SchoolEvent>> events() { return ApiResponse.ok(service.listEvents()); }
    @PostMapping("/events") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<SchoolEvent> createEvent(@RequestBody SchoolEvent e) { return ApiResponse.ok(service.createEvent(e)); }

    @GetMapping("/notifications") public ApiResponse<List<Notification>> notifications() { return ApiResponse.ok(service.listNotifications()); }
    @PostMapping("/notifications") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER','RECEPTIONIST')")
    public ApiResponse<Notification> sendNotification(@RequestBody Notification n) { return ApiResponse.ok(service.sendNotification(n)); }
    @PatchMapping("/notifications/{id}/read") public ApiResponse<Void> readNotif(@PathVariable Long id) {
        service.markNotificationRead(id); return ApiResponse.ok("Marked read", null);
    }
    @GetMapping("/notifications/preferences") public ApiResponse<NotificationPreference> getPref() { return ApiResponse.ok(service.getNotificationPreference()); }
    @PutMapping("/notifications/preferences") public ApiResponse<NotificationPreference> updPref(@RequestBody NotificationPreference p) {
        return ApiResponse.ok(service.updateNotificationPreference(p));
    }

    @GetMapping("/communications") public ApiResponse<List<SupportTicket>> comms() { return ApiResponse.ok(service.listCommunications()); }
    @PostMapping("/communications") public ApiResponse<SupportTicket> createComm(@RequestBody SupportTicket t) { return ApiResponse.ok(service.createCommunication(t)); }
    @PatchMapping("/communications/{id}/reply")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER','RECEPTIONIST')")
    public ApiResponse<SupportTicket> replyComm(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(service.replyCommunication(id, body.get("replyText"), body.get("status")));
    }

    @GetMapping("/certificates") public ApiResponse<List<Certificate>> certs() { return ApiResponse.ok(service.listCertificates()); }
    @PostMapping("/certificates") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Certificate> issueCert(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.issueCertificate(
                Long.valueOf(body.get("studentId").toString()),
                String.valueOf(body.get("certificateType")),
                body.get("purpose") != null ? body.get("purpose").toString() : "Official Use"));
    }
    @GetMapping("/certificates/{id}/pdf")
    public ResponseEntity<byte[]> certPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.certificatePdf(id));
    }

    @GetMapping("/analytics/dashboard")
    public ApiResponse<DashboardSummary> dashboard(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(service.dashboardSummary(schoolId));
    }

    @GetMapping("/reports/export")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','ACCOUNTANT','HR_MANAGER','LIBRARIAN','TRANSPORT_MANAGER','HOSTEL_WARDEN')")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam(defaultValue = "students") String type,
            @RequestParam(defaultValue = "pdf") String format) {
        byte[] bytes = service.exportReport(type, format);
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
