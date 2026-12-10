package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.OperationsAnalyticsService;
import com.scholario.util.ExcelExportUtil;
import com.scholario.util.PdfReportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OperationsAnalyticsServiceImpl implements OperationsAnalyticsService {

    private final TransportVehicleRepository vehicleRepo;
    private final DriverRepository driverRepo;
    private final TransportRouteRepository routeRepo;
    private final RouteStopRepository stopRepo;
    private final StudentTransportRepository stTransRepo;
    private final EmployeeRepository empRepo;
    private final EmployeeAttendanceRepository empAttRepo;
    private final LeaveRequestRepository leaveRepo;
    private final SalaryStructureRepository ssRepo;
    private final PayrollRepository payrollRepo;
    private final PayslipRepository payslipRepo;
    private final HostelRepository hostelRepo;
    private final HostelRoomRepository roomRepo;
    private final RoomAllocationRepository allocRepo;
    private final HostelAttendanceRepository hostelAttRepo;
    private final HostelComplaintRepository complaintRepo;
    private final SupplierRepository supplierRepo;
    private final InventoryItemRepository invItemRepo;
    private final PurchaseOrderRepository poRepo;
    private final AssetRepository assetRepo;
    private final SchoolEventRepository eventRepo;
    private final NotificationRepository notifRepo;
    private final NotificationPreferenceRepository prefRepo;
    private final SupportTicketRepository ticketRepo;
    private final CertificateRepository certRepo;
    private final StudentRepository studentRepo;
    private final SchoolRepository schoolRepo;
    private final TeacherRepository teacherRepo;
    private final ClassRoomRepository classRepo;
    private final AdmissionRepository admRepo;
    private final AttendanceRepository attRepo;
    private final ExaminationRepository examRepo;
    private final FeeInvoiceRepository invoiceRepo;
    private final PaymentRepository paymentRepo;
    private final RefundRepository refundRepo;
    private final SchoolExpenseRepository expenseRepo;
    private final LibraryBookRepository bookRepo;
    private final BookIssueRepository bookIssueRepo;
    private final UserRepository userRepo;
    private final TenantAccessHelper tenant;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.host:}")
    private String smtpHost;
    @Value("${app.integrations.smtp-from:noreply@scholario.local}")
    private String smtpFrom;
    @Value("${app.integrations.gps-provider-url:}")
    private String gpsProviderUrl;

    // --- Transport ---
    @Override public List<TransportVehicle> listVehicles() { return vehicleRepo.findBySchoolIdOrderByVehicleNumberAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public TransportVehicle createVehicle(TransportVehicle v) { v.setSchoolId(tenant.current().getSchoolId()); return vehicleRepo.save(v); }
    @Override public List<Driver> listDrivers() { return driverRepo.findBySchoolIdOrderByFullNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Driver createDriver(Driver d) { d.setSchoolId(tenant.current().getSchoolId()); return driverRepo.save(d); }
    @Override public List<TransportRoute> listRoutes() { return routeRepo.findBySchoolIdOrderByRouteCodeAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public TransportRoute createRoute(TransportRoute r) { r.setSchoolId(tenant.current().getSchoolId()); return routeRepo.save(r); }
    @Override public List<RouteStop> listStops(Long routeId) { return stopRepo.findByRouteIdOrderByStopOrderAsc(routeId); }
    @Override @Transactional public RouteStop addStop(RouteStop rs) { return stopRepo.save(rs); }

    @Override
    public List<StudentTransport> listTransportAllocations() {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return stTransRepo.findByStudentId(tenant.getOwnStudentOrThrow(p.getId()).getId()).map(List::of).orElse(List.of());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            return tenant.getLinkedChildIds(p.getId()).stream()
                    .map(cid -> stTransRepo.findByStudentId(cid).orElse(null)).filter(Objects::nonNull).toList();
        }
        return stTransRepo.findBySchoolId(p.getSchoolId());
    }

    @Override
    @Transactional
    public StudentTransport allocateTransport(Long studentId, Long routeId, Long stopId) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        TransportRoute route = routeRepo.findById(routeId).orElseThrow(() -> AppException.notFound("Route not found"));
        tenant.assertSchoolMatch(route.getSchoolId());
        TransportVehicle vehicle = vehicleRepo.findById(route.getVehicleId()).orElseThrow();
        long currentAssigned = stTransRepo.countByRouteIdAndStatus(routeId, "ACTIVE");
        if (currentAssigned >= vehicle.getCapacity()) {
            throw AppException.conflict("Vehicle capacity reached (" + vehicle.getCapacity() + " seats) for route " + route.getRouteCode());
        }
        StudentTransport st = stTransRepo.findByStudentId(studentId)
                .orElseGet(() -> StudentTransport.builder().schoolId(s.getSchoolId()).studentId(studentId).build());
        st.setRouteId(routeId);
        st.setStopId(stopId);
        st.setStatus("ACTIVE");
        return stTransRepo.save(st);
    }

    @Override
    public Map<String, Object> transportTelemetry() {
        boolean configured = gpsProviderUrl != null && !gpsProviderUrl.isBlank();
        List<TransportVehicle> vehicles = listVehicles();
        return Map.of(
                "demoMode", !configured,
                "notice", configured ? "Connected to GPS telemetry provider" : "Demo Mode: No live GPS hardware provider configured. Displaying simulated coordinates.",
                "vehicles", vehicles);
    }

    // --- HR & Payroll ---
    @Override public List<Employee> listEmployees() { return empRepo.findBySchoolIdOrderByFullNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Employee createEmployee(Employee e) { e.setSchoolId(tenant.current().getSchoolId()); return empRepo.save(e); }

    @Override public List<EmployeeAttendance> listEmployeeAttendance(LocalDate date) {
        return empAttRepo.findBySchoolIdAndAttendanceDate(tenant.current().getSchoolId(), date != null ? date : LocalDate.now());
    }

    @Override
    @Transactional
    public EmployeeAttendance markEmployeeAttendance(EmployeeAttendance ea) {
        Long sid = tenant.current().getSchoolId();
        EmployeeAttendance rec = empAttRepo.findByEmployeeIdAndAttendanceDate(ea.getEmployeeId(), ea.getAttendanceDate())
                .orElseGet(() -> EmployeeAttendance.builder().schoolId(sid).employeeId(ea.getEmployeeId()).attendanceDate(ea.getAttendanceDate()).build());
        rec.setStatus(ea.getStatus().toUpperCase());
        rec.setRemarks(ea.getRemarks());
        return empAttRepo.save(rec);
    }

    @Override
    public List<LeaveRequest> listLeaves() {
        UserPrincipal p = tenant.current();
        if ("TEACHER".equals(p.getRoleCode())) {
            return empRepo.findByUserId(p.getId()).map(e -> leaveRepo.findByEmployeeIdOrderByCreatedAtDesc(e.getId())).orElse(List.of());
        }
        return leaveRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public LeaveRequest requestLeave(LeaveRequest lr) {
        UserPrincipal p = tenant.current();
        lr.setSchoolId(p.getSchoolId());
        if (lr.getEmployeeId() == null) {
            lr.setEmployeeId(empRepo.findByUserId(p.getId()).map(Employee::getId)
                    .orElseThrow(() -> AppException.badRequest("Employee profile not linked")));
        }
        lr.setStatus("PENDING");
        return leaveRepo.save(lr);
    }

    @Override
    @Transactional
    public LeaveRequest approveLeave(Long id, String status) {
        LeaveRequest lr = leaveRepo.findById(id).orElseThrow(() -> AppException.notFound("Leave request not found"));
        tenant.assertSchoolMatch(lr.getSchoolId());
        lr.setStatus(status.toUpperCase());
        lr.setApprovedBy(tenant.current().getId());
        return leaveRepo.save(lr);
    }

    @Override public List<SalaryStructure> listSalaryStructures() { return ssRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public SalaryStructure upsertSalaryStructure(SalaryStructure ss) {
        Long sid = tenant.current().getSchoolId();
        SalaryStructure existing = ssRepo.findByEmployeeId(ss.getEmployeeId()).orElse(new SalaryStructure());
        existing.setSchoolId(sid);
        existing.setEmployeeId(ss.getEmployeeId());
        existing.setBasicSalary(ss.getBasicSalary());
        existing.setHraAllowance(ss.getHraAllowance());
        existing.setOtherAllowances(ss.getOtherAllowances());
        existing.setPfDeduction(ss.getPfDeduction());
        existing.setTaxDeduction(ss.getTaxDeduction());
        return ssRepo.save(existing);
    }

    @Override
    public List<Payroll> listPayrolls() {
        UserPrincipal p = tenant.current();
        if ("TEACHER".equals(p.getRoleCode())) {
            return empRepo.findByUserId(p.getId()).map(e -> payrollRepo.findByEmployeeIdOrderByPayYearDescPayMonthDesc(e.getId())).orElse(List.of());
        }
        return payrollRepo.findBySchoolIdOrderByPayYearDescPayMonthDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Payroll processPayroll(PayrollProcessRequest req) {
        Employee emp = empRepo.findById(req.employeeId()).orElseThrow(() -> AppException.notFound("Employee not found"));
        tenant.assertSchoolMatch(emp.getSchoolId());
        if (payrollRepo.findByEmployeeIdAndPayMonthAndPayYear(emp.getId(), req.payMonth(), req.payYear()).isPresent()) {
            throw AppException.conflict("Payroll already processed for " + emp.getFullName() + " for " + req.payMonth() + "/" + req.payYear());
        }
        SalaryStructure ss = ssRepo.findByEmployeeId(emp.getId())
                .orElseThrow(() -> AppException.badRequest("Configure salary structure for employee before processing payroll"));
        int unpaidLeaveDays = leaveRepo.findByEmployeeIdOrderByCreatedAtDesc(emp.getId()).stream()
                .filter(l -> "APPROVED".equals(l.getStatus()) && "UNPAID".equalsIgnoreCase(l.getLeaveType())
                        && l.getStartDate().getMonthValue() == req.payMonth() && l.getStartDate().getYear() == req.payYear())
                .mapToInt(LeaveRequest::getDaysCount).sum();

        BigDecimal allowances = ss.getHraAllowance().add(ss.getOtherAllowances());
        BigDecimal bonus = req.bonus() != null ? req.bonus() : BigDecimal.ZERO;
        BigDecimal deductions = ss.getPfDeduction().add(ss.getTaxDeduction());
        BigDecimal dailyRate = ss.getBasicSalary().divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);
        BigDecimal leaveDed = dailyRate.multiply(BigDecimal.valueOf(unpaidLeaveDays));
        BigDecimal net = ss.getBasicSalary().add(allowances).add(bonus).subtract(deductions).subtract(leaveDed).max(BigDecimal.ZERO);

        Payroll p = payrollRepo.save(Payroll.builder()
                .schoolId(emp.getSchoolId()).employeeId(emp.getId())
                .payMonth(req.payMonth()).payYear(req.payYear())
                .basicSalary(ss.getBasicSalary()).allowances(allowances).bonus(bonus)
                .deductions(deductions).leaveDeductions(leaveDed).netSalary(net)
                .status("PROCESSED").build());
        payslipRepo.save(Payslip.builder().payrollId(p.getId())
                .payslipNumber("PSL-" + req.payYear() + req.payMonth() + "-" + emp.getId()).build());
        tenant.audit(emp.getSchoolId(), "PROCESS_PAYROLL", "Payroll", p.getId(), "Processed salary for " + emp.getEmployeeCode());
        return p;
    }

    @Override
    @Transactional
    public Payroll approvePayroll(Long id) {
        Payroll p = payrollRepo.findById(id).orElseThrow(() -> AppException.notFound("Payroll not found"));
        tenant.assertSchoolMatch(p.getSchoolId());
        p.setStatus("PAID");
        p.setApprovedBy(tenant.current().getId());
        p.setPaidAt(Instant.now());
        return payrollRepo.save(p);
    }

    @Override
    public byte[] payslipPdf(Long payrollId) {
        Payroll p = payrollRepo.findById(payrollId).orElseThrow(() -> AppException.notFound("Payroll not found"));
        tenant.assertSchoolMatch(p.getSchoolId());
        Employee emp = empRepo.findById(p.getEmployeeId()).orElseThrow();
        UserPrincipal up = tenant.current();
        if ("TEACHER".equals(up.getRoleCode()) && !Objects.equals(emp.getUserId(), up.getId())) {
            throw AppException.forbidden("Employees may only download their own payslips");
        }
        Payslip slip = payslipRepo.findByPayrollId(payrollId)
                .orElseGet(() -> payslipRepo.save(Payslip.builder().payrollId(payrollId)
                        .payslipNumber("PSL-" + p.getPayYear() + p.getPayMonth() + "-" + emp.getId()).build()));
        School school = schoolRepo.findById(p.getSchoolId()).orElse(null);
        return PdfReportUtil.generatePayslip(school, emp, p, slip);
    }

    // --- Hostel ---
    @Override public List<Hostel> listHostels() { return hostelRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Hostel createHostel(Hostel h) { h.setSchoolId(tenant.current().getSchoolId()); return hostelRepo.save(h); }
    @Override public List<HostelRoom> listHostelRooms(Long hostelId) {
        return hostelId != null ? roomRepo.findByHostelIdOrderByRoomNumberAsc(hostelId)
                : roomRepo.findBySchoolIdOrderByRoomNumberAsc(tenant.current().getSchoolId());
    }
    @Override @Transactional public HostelRoom createHostelRoom(HostelRoom r) { r.setSchoolId(tenant.current().getSchoolId()); return roomRepo.save(r); }
    @Override public List<RoomAllocation> listRoomAllocations() { return allocRepo.findBySchoolIdOrderByAllocatedAtDesc(tenant.current().getSchoolId()); }

    @Override
    @Transactional
    public RoomAllocation allocateRoom(Long roomId, Long studentId, String bedNumber) {
        HostelRoom room = roomRepo.findById(roomId).orElseThrow(() -> AppException.notFound("Hostel room not found"));
        tenant.assertSchoolMatch(room.getSchoolId());
        Student stu = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(stu.getSchoolId());
        if (allocRepo.existsByStudentIdAndStatus(studentId, "ACTIVE")) {
            throw AppException.conflict("Student already has an active hostel room allocation");
        }
        if (room.getOccupiedCount() >= room.getCapacity()) {
            throw AppException.conflict("Hostel room " + room.getRoomNumber() + " is at full capacity");
        }
        room.setOccupiedCount(room.getOccupiedCount() + 1);
        room.setStatus(room.getOccupiedCount() >= room.getCapacity() ? "FULL" : "AVAILABLE");
        roomRepo.save(room);
        return allocRepo.save(RoomAllocation.builder()
                .schoolId(room.getSchoolId()).roomId(roomId).studentId(studentId)
                .bedNumber(bedNumber != null ? bedNumber : "BED-" + room.getOccupiedCount()).status("ACTIVE").build());
    }

    @Override
    @Transactional
    public RoomAllocation vacateRoom(Long allocationId) {
        RoomAllocation ra = allocRepo.findById(allocationId).orElseThrow(() -> AppException.notFound("Allocation not found"));
        tenant.assertSchoolMatch(ra.getSchoolId());
        if ("VACATED".equals(ra.getStatus())) return ra;
        ra.setStatus("VACATED");
        ra.setVacatedAt(Instant.now());
        HostelRoom room = roomRepo.findById(ra.getRoomId()).orElseThrow();
        room.setOccupiedCount(Math.max(0, room.getOccupiedCount() - 1));
        room.setStatus("AVAILABLE");
        roomRepo.save(room);
        return allocRepo.save(ra);
    }

    @Override public List<HostelAttendance> listHostelAttendance(LocalDate date) {
        return hostelAttRepo.findBySchoolIdAndAttendanceDate(tenant.current().getSchoolId(), date != null ? date : LocalDate.now());
    }
    @Override @Transactional public HostelAttendance markHostelAttendance(HostelAttendance ha) {
        Long sid = tenant.current().getSchoolId();
        HostelAttendance rec = hostelAttRepo.findByStudentIdAndAttendanceDate(ha.getStudentId(), ha.getAttendanceDate())
                .orElseGet(() -> HostelAttendance.builder().schoolId(sid).hostelId(ha.getHostelId()).studentId(ha.getStudentId()).attendanceDate(ha.getAttendanceDate()).build());
        rec.setStatus(ha.getStatus().toUpperCase());
        return hostelAttRepo.save(rec);
    }
    @Override public List<HostelComplaint> listHostelComplaints() { return complaintRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public HostelComplaint createHostelComplaint(HostelComplaint hc) { hc.setSchoolId(tenant.current().getSchoolId()); return complaintRepo.save(hc); }
    @Override @Transactional public HostelComplaint resolveHostelComplaint(Long id, String status, String resolutionNotes) {
        HostelComplaint hc = complaintRepo.findById(id).orElseThrow(() -> AppException.notFound("Complaint not found"));
        tenant.assertSchoolMatch(hc.getSchoolId());
        hc.setStatus(status.toUpperCase());
        hc.setResolutionNotes(resolutionNotes);
        return complaintRepo.save(hc);
    }

    // --- Inventory ---
    @Override public List<Supplier> listSuppliers() { return supplierRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Supplier createSupplier(Supplier s) { s.setSchoolId(tenant.current().getSchoolId()); return supplierRepo.save(s); }
    @Override public List<InventoryItem> listInventoryItems() { return invItemRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public InventoryItem createInventoryItem(InventoryItem item) { item.setSchoolId(tenant.current().getSchoolId()); return invItemRepo.save(item); }
    @Override @Transactional public InventoryItem adjustInventoryStock(Long itemId, int delta) {
        InventoryItem item = invItemRepo.findById(itemId).orElseThrow(() -> AppException.notFound("Inventory item not found"));
        tenant.assertSchoolMatch(item.getSchoolId());
        int next = item.getQuantity() + delta;
        if (next < 0) throw AppException.badRequest("Insufficient stock quantity");
        item.setQuantity(next);
        return invItemRepo.save(item);
    }
    @Override public List<PurchaseOrder> listPurchaseOrders() { return poRepo.findBySchoolIdOrderByOrderedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public PurchaseOrder createPurchaseOrder(PurchaseOrder po) {
        po.setSchoolId(tenant.current().getSchoolId());
        po.setPoNumber("PO-" + (System.currentTimeMillis() % 1000000));
        return poRepo.save(po);
    }
    @Override @Transactional public PurchaseOrder receivePurchaseOrder(Long poId) {
        PurchaseOrder po = poRepo.findById(poId).orElseThrow(() -> AppException.notFound("PO not found"));
        tenant.assertSchoolMatch(po.getSchoolId());
        if (!"RECEIVED".equals(po.getStatus())) {
            po.setStatus("RECEIVED");
            InventoryItem item = invItemRepo.findById(po.getItemId()).orElseThrow();
            item.setQuantity(item.getQuantity() + po.getQuantity());
            invItemRepo.save(item);
        }
        return poRepo.save(po);
    }
    @Override public List<Asset> listAssets() { return assetRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Asset createAsset(Asset a) { a.setSchoolId(tenant.current().getSchoolId()); return assetRepo.save(a); }

    // --- Events, Notifications, Comms, Certificates ---
    @Override public List<SchoolEvent> listEvents() {
        UserPrincipal p = tenant.current();
        return eventRepo.findBySchoolIdOrderByEventDateAsc(p.getSchoolId()).stream()
                .filter(e -> "ALL".equalsIgnoreCase(e.getTargetRoles()) || e.getTargetRoles().contains(p.getRoleCode())
                        || Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL").contains(p.getRoleCode()))
                .toList();
    }
    @Override @Transactional public SchoolEvent createEvent(SchoolEvent e) { e.setSchoolId(tenant.current().getSchoolId()); return eventRepo.save(e); }

    @Override
    public List<Notification> listNotifications() {
        UserPrincipal p = tenant.current();
        if (Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL").contains(p.getRoleCode())) {
            return notifRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
        }
        return notifRepo.findByUserIdOrTargetRoleOrderByCreatedAtDesc(p.getId(), p.getRoleCode()).stream()
                .filter(n -> Objects.equals(n.getSchoolId(), p.getSchoolId()))
                .toList();
    }

    @Override
    @Transactional
    public Notification sendNotification(Notification n) {
        Long sid = tenant.current().getSchoolId();
        n.setSchoolId(sid);
        String ch = n.getChannel() != null ? n.getChannel().toUpperCase() : "IN_APP";
        n.setChannel(ch);
        if ("EMAIL".equals(ch)) {
            if (mailSender != null && smtpHost != null && !smtpHost.isBlank()) {
                String recipient = n.getUserId() != null ? userRepo.findById(n.getUserId()).map(User::getEmail).orElse(null) : null;
                if (recipient != null) {
                    try {
                        SimpleMailMessage msg = new SimpleMailMessage();
                        msg.setFrom(smtpFrom);
                        msg.setTo(recipient);
                        msg.setSubject(n.getTitle());
                        msg.setText(n.getMessage());
                        mailSender.send(msg);
                        n.setDeliveryStatus("EMAIL_SENT");
                    } catch (Exception ex) {
                        n.setDeliveryStatus("EMAIL_FAILED");
                    }
                } else {
                    n.setDeliveryStatus("EMAIL_SKIPPED_NO_RECIPIENT");
                }
            } else {
                n.setDeliveryStatus("PROVIDER_UNCONFIGURED");
            }
        } else if ("SMS".equals(ch)) {
            n.setDeliveryStatus("PROVIDER_UNCONFIGURED");
        } else {
            n.setDeliveryStatus("IN_APP_DELIVERED");
        }
        return notifRepo.save(n);
    }

    @Override @Transactional public void markNotificationRead(Long id) {
        notifRepo.findById(id).ifPresent(n -> { n.setRead(true); notifRepo.save(n); });
    }

    @Override public NotificationPreference getNotificationPreference() {
        Long uid = tenant.current().getId();
        return prefRepo.findByUserId(uid).orElseGet(() -> prefRepo.save(NotificationPreference.builder().userId(uid).build()));
    }
    @Override @Transactional public NotificationPreference updateNotificationPreference(NotificationPreference pref) {
        NotificationPreference existing = getNotificationPreference();
        existing.setEmailEnabled(pref.isEmailEnabled());
        existing.setSmsEnabled(pref.isSmsEnabled());
        existing.setInAppEnabled(pref.isInAppEnabled());
        return prefRepo.save(existing);
    }

    @Override
    public List<SupportTicket> listCommunications() {
        UserPrincipal p = tenant.current();
        if (Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER", "RECEPTIONIST").contains(p.getRoleCode())) {
            return ticketRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
        }
        return ticketRepo.findByCreatedByUserIdOrderByCreatedAtDesc(p.getId());
    }

    @Override
    @Transactional
    public SupportTicket createCommunication(SupportTicket t) {
        UserPrincipal p = tenant.current();
        t.setSchoolId(p.getSchoolId());
        t.setCreatedByUserId(p.getId());
        t.setStatus("OPEN");
        return ticketRepo.save(t);
    }

    @Override
    @Transactional
    public SupportTicket replyCommunication(Long id, String replyText, String status) {
        SupportTicket t = ticketRepo.findById(id).orElseThrow(() -> AppException.notFound("Communication thread not found"));
        tenant.assertSchoolMatch(t.getSchoolId());
        t.setReplyText(replyText);
        t.setStatus(status != null ? status.toUpperCase() : "RESPONDED");
        return ticketRepo.save(t);
    }

    @Override
    public List<Certificate> listCertificates() {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return certRepo.findByStudentIdOrderByIssuedDateDesc(tenant.getOwnStudentOrThrow(p.getId()).getId());
        }
        return certRepo.findBySchoolIdOrderByIssuedDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Certificate issueCertificate(Long studentId, String type, String purpose) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        Certificate c = certRepo.save(Certificate.builder()
                .schoolId(s.getSchoolId()).studentId(studentId)
                .certificateNumber("CERT-" + System.currentTimeMillis() % 1000000)
                .certificateType(type.toUpperCase()).purpose(purpose)
                .issuedDate(LocalDate.now()).issuedBy(tenant.current().getId()).build());
        tenant.audit(s.getSchoolId(), "ISSUE_CERTIFICATE", "Certificate", c.getId(), "Issued " + type + " for " + s.getAdmissionNumber());
        return c;
    }

    @Override
    public byte[] certificatePdf(Long id) {
        Certificate c = certRepo.findById(id).orElseThrow(() -> AppException.notFound("Certificate not found"));
        Student s = studentRepo.findById(c.getStudentId()).orElseThrow();
        tenant.assertStudentAccess(s);
        School school = schoolRepo.findById(c.getSchoolId()).orElse(null);
        return PdfReportUtil.generateCertificate(school, s, c);
    }

    // --- Analytics & Reports ---
    @Override
    public DashboardSummary dashboardSummary(Long schoolId) {
        UserPrincipal p = tenant.current();
        Long sid = tenant.resolveSchoolId(schoolId);
        Map<String, Object> kpis = new LinkedHashMap<>();
        List<Map<String, Object>> chart = new ArrayList<>();
        List<Map<String, Object>> secChart = new ArrayList<>();

        if (p.isSuperAdmin()) {
            List<School> schools = schoolRepo.findByDeletedFalseOrderByIdAsc();
            kpis.put("totalSchools", schools.size());
            kpis.put("activeSchools", schoolRepo.countByDeletedFalseAndStatus("ACTIVE"));
            kpis.put("totalStudents", studentRepo.countByDeletedFalse());
            kpis.put("totalUsers", userRepo.count());
            for (School sc : schools) {
                chart.add(Map.of("name", sc.getCode(), "students", studentRepo.countBySchoolIdAndDeletedFalse(sc.getId()),
                        "teachers", teacherRepo.countBySchoolId(sc.getId())));
            }
        } else {
            long stuCount = studentRepo.countBySchoolIdAndDeletedFalse(sid);
            long teachCount = teacherRepo.countBySchoolId(sid);
            long classCount = classRepo.countBySchoolId(sid);
            long pendingAdm = admRepo.countBySchoolIdAndStatusIn(sid, List.of("ENQUIRY", "SUBMITTED", "DOCS_VERIFIED", "INTERVIEW_SCHEDULED"));
            List<FeeInvoice> invoices = invoiceRepo.findBySchoolIdOrderByCreatedAtDesc(sid);
            BigDecimal collected = invoices.stream().map(FeeInvoice::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal outstanding = invoices.stream().map(FeeInvoice::getBalanceAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            List<Attendance> todayAtt = attRepo.findBySchoolIdAndAttendanceDate(sid, LocalDate.now());
            long presentToday = todayAtt.stream().filter(a -> "PRESENT".equals(a.getStatus())).count();
            long lowStock = invItemRepo.findBySchoolIdOrderByNameAsc(sid).stream().filter(i -> i.getQuantity() <= i.getMinThreshold()).count();

            kpis.put("totalStudents", stuCount);
            kpis.put("totalTeachers", teachCount);
            kpis.put("totalClasses", classCount);
            kpis.put("pendingAdmissions", pendingAdm);
            kpis.put("todayPresent", presentToday);
            kpis.put("todayAttendanceTotal", todayAtt.size());
            kpis.put("upcomingExams", examRepo.findBySchoolIdOrderByStartDateDesc(sid).size());
            kpis.put("feeCollected", collected);
            kpis.put("feeOutstanding", outstanding);
            kpis.put("totalEmployees", empRepo.countBySchoolId(sid));
            kpis.put("libraryBooks", bookRepo.findBySchoolIdOrderByTitleAsc(sid).size());
            kpis.put("issuedBooks", bookIssueRepo.findBySchoolIdOrderByIssueDateDesc(sid).stream().filter(b -> !"RETURNED".equals(b.getStatus())).count());
            kpis.put("transportRoutes", routeRepo.findBySchoolIdOrderByRouteCodeAsc(sid).size());
            kpis.put("hostelRooms", roomRepo.findBySchoolIdOrderByRoomNumberAsc(sid).size());
            kpis.put("lowStockItems", lowStock);
            kpis.put("totalExpenses", expenseRepo.findBySchoolIdOrderByExpenseDateDesc(sid).stream().map(SchoolExpense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            kpis.put("totalRefunds", refundRepo.findBySchoolIdOrderByCreatedAtDesc(sid).stream().map(Refund::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));

            chart.add(Map.of("name", "Collected", "amount", collected));
            chart.add(Map.of("name", "Outstanding", "amount", outstanding));
            for (ClassRoom c : classRepo.findBySchoolIdOrderByNumericLevelAsc(sid)) {
                long count = studentRepo.findBySchoolIdAndDeletedFalseOrderByRollNumberAscFullNameAsc(sid).stream()
                        .filter(s -> Objects.equals(s.getCurrentClassId(), c.getId())).count();
                secChart.add(Map.of("name", c.getName(), "students", count));
            }
        }
        return new DashboardSummary(p.getRoleCode(), kpis, chart, secChart, true);
    }

    @Override
    public byte[] exportReport(String type, String format) {
        Long sid = tenant.current().getSchoolId();
        School school = schoolRepo.findById(sid).orElse(null);
        List<String> headers;
        List<List<String>> rows = new ArrayList<>();
        String title;

        switch (type.toLowerCase()) {
            case "fees" -> {
                title = "FEE COLLECTION & OUTSTANDING REPORT";
                headers = List.of("Invoice #", "Title", "Due Date", "Total", "Paid", "Balance", "Status");
                for (FeeInvoice i : invoiceRepo.findBySchoolIdOrderByCreatedAtDesc(sid)) {
                    rows.add(List.of(i.getInvoiceNumber(), i.getTitle(), String.valueOf(i.getDueDate()),
                            String.valueOf(i.getTotalAmount()), String.valueOf(i.getPaidAmount()),
                            String.valueOf(i.getBalanceAmount()), i.getStatus()));
                }
            }
            case "attendance" -> {
                title = "DAILY ATTENDANCE REPORT";
                headers = List.of("Date", "Student ID", "Class ID", "Section ID", "Status", "Remarks");
                for (Attendance a : attRepo.findBySchoolIdAndAttendanceDate(sid, LocalDate.now())) {
                    rows.add(List.of(String.valueOf(a.getAttendanceDate()), String.valueOf(a.getStudentId()),
                            String.valueOf(a.getClassRoomId()), String.valueOf(a.getSectionId()), a.getStatus(),
                            a.getRemarks() != null ? a.getRemarks() : ""));
                }
            }
            case "payroll" -> {
                title = "PAYROLL REPORT";
                headers = List.of("Employee ID", "Month/Year", "Basic", "Allowances", "Deductions", "Net Salary", "Status");
                for (Payroll p : payrollRepo.findBySchoolIdOrderByPayYearDescPayMonthDesc(sid)) {
                    rows.add(List.of(String.valueOf(p.getEmployeeId()), p.getPayMonth() + "/" + p.getPayYear(),
                            String.valueOf(p.getBasicSalary()), String.valueOf(p.getAllowances()),
                            String.valueOf(p.getDeductions()), String.valueOf(p.getNetSalary()), p.getStatus()));
                }
            }
            case "library" -> {
                title = "LIBRARY CATALOG REPORT";
                headers = List.of("ISBN", "Title", "Author", "Total Copies", "Available", "Status");
                for (LibraryBook b : bookRepo.findBySchoolIdOrderByTitleAsc(sid)) {
                    rows.add(List.of(b.getIsbn(), b.getTitle(), b.getAuthor(), String.valueOf(b.getTotalCopies()),
                            String.valueOf(b.getAvailableCopies()), b.getStatus()));
                }
            }
            case "inventory" -> {
                title = "INVENTORY STOCK REPORT";
                headers = List.of("Item Code", "Name", "Category", "Quantity", "Min Threshold", "Unit Cost");
                for (InventoryItem i : invItemRepo.findBySchoolIdOrderByNameAsc(sid)) {
                    rows.add(List.of(i.getItemCode(), i.getName(), i.getCategory(), String.valueOf(i.getQuantity()),
                            String.valueOf(i.getMinThreshold()), String.valueOf(i.getUnitCost())));
                }
            }
            default -> {
                title = "STUDENT DIRECTORY REPORT";
                headers = List.of("Admission No", "Student Code", "Full Name", "Gender", "DOB", "Status");
                for (Student s : studentRepo.findBySchoolIdAndDeletedFalseOrderByRollNumberAscFullNameAsc(sid)) {
                    rows.add(List.of(s.getAdmissionNumber(), s.getStudentCode(), s.getFullName(),
                            s.getGender(), String.valueOf(s.getDateOfBirth()), s.getStatus()));
                }
            }
        }
        return switch (format.toLowerCase()) {
            case "xlsx", "excel" -> ExcelExportUtil.toExcel(type.toUpperCase(), headers, rows);
            case "csv" -> ExcelExportUtil.toCsv(headers, rows);
            default -> PdfReportUtil.generateGenericTablePdf(school, title, headers, rows);
        };
    }
}
