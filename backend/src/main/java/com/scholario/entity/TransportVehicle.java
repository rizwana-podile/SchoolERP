package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "transport_vehicles")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TransportVehicle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "vehicle_number", nullable = false, length = 40)
    private String vehicleNumber;

    @Builder.Default @Column(name = "vehicle_type", nullable = false, length = 40)
    private String vehicleType = "SCHOOL_BUS";

    @Builder.Default @Column(nullable = false)
    private int capacity = 40;

    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;

    @Column(name = "maintenance_notes")
    private String maintenanceNotes;

    @Builder.Default @Column(name = "gps_demo_lat")
    private Double gpsDemoLat = 28.6139;

    @Builder.Default @Column(name = "gps_demo_lng")
    private Double gpsDemoLng = 77.2090;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";
}
