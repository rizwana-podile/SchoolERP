package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface OperationsAnalyticsService {
    List<TransportVehicle> listVehicles();
    TransportVehicle createVehicle(TransportVehicle v);
    List<Driver> listDrivers();
    Driver createDriver(Driver d);
    List<TransportRoute> listRoutes();
    TransportRoute createRoute(TransportRoute r);
    List<RouteStop> listStops(Long routeId);
    RouteStop addStop(RouteStop rs);
    List<StudentTransport> listTransportAllocations();
    StudentTransport allocateTransport(Long studentId, Long routeId, Long stopId);
    Map<String, Object> transportTelemetry();

    List<Employee> listEmployees();
    Employee createEmployee(Employee e);
    List<EmployeeAttendance> listEmployeeAttendance(LocalDate date);
    EmployeeAttendance markEmployeeAttendance(EmployeeAttendance ea);
    List<LeaveRequest> listLeaves();
    LeaveRequest requestLeave(LeaveRequest lr);
    LeaveRequest approveLeave(Long id, String status);
    List<SalaryStructure> listSalaryStructures();
    SalaryStructure upsertSalaryStructure(SalaryStructure ss);
    List<Payroll> listPayrolls();
    Payroll processPayroll(PayrollProcessRequest req);
    Payroll approvePayroll(Long id);
    byte[] payslipPdf(Long payrollId);

    List<Hostel> listHostels();
    Hostel createHostel(Hostel h);
    List<HostelRoom> listHostelRooms(Long hostelId);
    HostelRoom createHostelRoom(HostelRoom r);
    List<RoomAllocation> listRoomAllocations();
    RoomAllocation allocateRoom(Long roomId, Long studentId, String bedNumber);
    RoomAllocation vacateRoom(Long allocationId);
    List<HostelAttendance> listHostelAttendance(LocalDate date);
    HostelAttendance markHostelAttendance(HostelAttendance ha);
    List<HostelComplaint> listHostelComplaints();
    HostelComplaint createHostelComplaint(HostelComplaint hc);
    HostelComplaint resolveHostelComplaint(Long id, String status, String resolutionNotes);

    List<Supplier> listSuppliers();
    Supplier createSupplier(Supplier s);
    List<InventoryItem> listInventoryItems();
    InventoryItem createInventoryItem(InventoryItem item);
    InventoryItem adjustInventoryStock(Long itemId, int delta);
    List<PurchaseOrder> listPurchaseOrders();
    PurchaseOrder createPurchaseOrder(PurchaseOrder po);
    PurchaseOrder receivePurchaseOrder(Long poId);
    List<Asset> listAssets();
    Asset createAsset(Asset a);

    List<SchoolEvent> listEvents();
    SchoolEvent createEvent(SchoolEvent e);
    List<Notification> listNotifications();
    Notification sendNotification(Notification n);
    void markNotificationRead(Long id);
    NotificationPreference getNotificationPreference();
    NotificationPreference updateNotificationPreference(NotificationPreference pref);

    List<SupportTicket> listCommunications();
    SupportTicket createCommunication(SupportTicket t);
    SupportTicket replyCommunication(Long id, String replyText, String status);

    List<Certificate> listCertificates();
    Certificate issueCertificate(Long studentId, String type, String purpose);
    byte[] certificatePdf(Long id);

    DashboardSummary dashboardSummary(Long schoolId);
    byte[] exportReport(String type, String format);
}
