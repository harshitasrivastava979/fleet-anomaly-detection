package com.can_service.can_services.services;

import com.can_service.can_services.entity.RawAggregate;
import com.can_service.can_services.entity.VehicleDaily;
import com.can_service.can_services.repository.SourceRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.round;

@Service
public class AggregationService {

    // sourceRepo will provide me with the aggregated data
    private SourceRepo sourceRepo;

    public AggregationService(SourceRepo sourceRepo) {
        this.sourceRepo = sourceRepo;
    }
    private static double round(double v, int scale) {
        return java.math.BigDecimal.valueOf(v)
                .setScale(scale, java.math.RoundingMode.HALF_UP)
                .doubleValue();
    }
    public List<VehicleDaily> vehicleDailies(String date){
        List<RawAggregate> aggregates = sourceRepo.aggregateByVehicle(date);

        List<VehicleDaily> result = new ArrayList<>();
        for(RawAggregate r : aggregates){
            double eh   = round(r.getEngineHours(), 4);
            double fuel = round(r.getFuelUsed(), 4);
            double dist = round(r.getDistanceM(), 0);
            double dur  = round(r.getDurationSecs() / 3600.0, 4);

            Double pfc       = eh > 0 ? round(fuel / eh, 4) : null;
            Double fuelPerKm = dist >= 5000 ? round(fuel / dist * 1000.0, 4) : null;
            Double distPerEh = eh > 0 ? round(dist / eh, 2) : null;

            result.add(new VehicleDaily(date, r.getVehicle(), eh, fuel, dist, dur,
                    pfc, fuelPerKm, distPerEh, r.getSegments()));
        }
        return result;
    }

}


