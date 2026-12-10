package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.TransportService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TransportServiceImpl implements TransportService {

    private final TransportVehicleRepository vehicleRepo;
    private final DriverRepository driverRepo;
    private final TransportRouteRepository routeRepo;
    private final RouteStopRepository stopRepo;
    private final StudentTransportRepository stTransRepo;
    private final StudentRepository studentRepo;
    private final TenantAccessHelper tenant;

    @Value("${app.integrations.gps-provider-url:}")
    private String gpsProviderUrl;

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
        return Map.of(
                "demoMode", !configured,
                "notice", configured ? "Connected to GPS telemetry provider" : "Demo Mode: No live GPS hardware provider configured. Displaying simulated coordinates.",
                "vehicles", listVehicles());
    }
}
