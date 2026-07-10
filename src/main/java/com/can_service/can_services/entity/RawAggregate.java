package com.can_service.can_services.entity;

import lombok.*;
import org.springframework.stereotype.Component;

@ToString
@Getter
@Setter
@Component
@AllArgsConstructor
@NoArgsConstructor
public class RawAggregate {
    int vehicle;
    double engineHours;
    double fuelUsed;
    double distanceM;
    double durationSecs;
    int segments;



}
