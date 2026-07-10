package com.can_service.can_services.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Anomaly {

    private String date;
    private int vehicle;
    private double engineHours;
    private double fuelUsedMl;
    private double distanceM;
    private double durationHrs;
    private Double pfc;
    private Double fuelPerKm;
    private Double distPerEh;
    private int segments;
    private String anomalyType;
    private String anomalyReason;
    private Double pfcZ;
    private Double ehZ;
    private Double fuelPerKmZ;
    private Double fuelTotalZ;


}
