package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "route_stops")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RouteStop {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "route_id", nullable = false)
    private Long routeId;

    @Column(name = "stop_name", nullable = false, length = 120)
    private String stopName;

    @Column(name = "stop_order", nullable = false)
    private int stopOrder;

    @Column(name = "pickup_time", nullable = false, length = 20)
    private String pickupTime;

    @Column(name = "drop_time", nullable = false, length = 20)
    private String dropTime;
}
