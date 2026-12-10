package com.scholario.service;

import com.scholario.entity.*;
import java.util.List;
import java.util.Map;

public interface TransportService {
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
}
