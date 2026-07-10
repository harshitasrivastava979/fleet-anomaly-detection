package com.can_service.can_services.entity;

import lombok.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@ToString
@Component
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VehicleDaily {


    private String date;
    private int vehicle;
    private double engineHours;
    private double fuelUsedMl;
    private double distanceM;
    private double durationHrs;
    private Double pfc;          // null when engineHours == 0
    private Double fuelPerKm;    // null when distance below threshold
    private Double distPerEh;    // null when engineHours == 0
    private int segments;


}
