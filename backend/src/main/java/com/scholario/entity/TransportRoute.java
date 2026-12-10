package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "transport_routes")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TransportRoute {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "route_code", nullable = false, length = 30)
    private String routeCode;

    @Column(name = "route_name", nullable = false, length = 120)
    private String routeName;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "driver_id", nullable = false)
    private Long driverId;

    @Builder.Default @Column(name = "monthly_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyFee = BigDecimal.valueOf(1500);

    @Column(name = "schedule_summary", length = 120)
    private String scheduleSummary;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";
}
