package com.can_service.can_services.services;

import com.can_service.can_services.entity.VehicleDaily;

import java.util.List;

public class FleetStats {

    public record Stat(double mean, double std, int n) {}

    public final Stat pfc, eh, fuel, fuelPerKm, dist;

    private FleetStats(Stat pfc, Stat eh, Stat fuel, Stat fuelPerKm, Stat dist) {
        this.pfc = pfc; this.eh = eh; this.fuel = fuel;
        this.fuelPerKm = fuelPerKm; this.dist = dist;
    }

    public static FleetStats compute(List<VehicleDaily> summary) {
        List<VehicleDaily> rows = summary.stream()
                .filter(r -> r.getEngineHours() < 24.0)
                .toList();

        Stat pfc = stat(rows.stream()
                .filter(r -> r.getPfc() != null)
                .map(VehicleDaily::getPfc).toList());

        Stat eh = stat(rows.stream()
                .filter(r -> r.getEngineHours() > 0)          // <-- add this line
                .map(VehicleDaily::getEngineHours).toList());

        Stat fuel = stat(rows.stream()
                .filter(r -> r.getFuelUsedMl() > 0)
                .map(VehicleDaily::getFuelUsedMl).toList());

        Stat fuelPerKm = stat(rows.stream()
                .filter(r -> r.getFuelPerKm() != null && r.getDistanceM() >= 5000)
                .map(VehicleDaily::getFuelPerKm).toList());

        Stat dist = stat(rows.stream()
                .filter(r -> r.getDistanceM() > 0)
                .map(VehicleDaily::getDistanceM).toList());

        return new FleetStats(pfc, eh, fuel, fuelPerKm, dist);
    }

    private static Stat stat(List<Double> values) {
        List<Double> v = values.stream().filter(x -> x != null).toList();
        int n = v.size();
        if (n < 2) return new Stat(0, 0, n);
        double mean = v.stream().mapToDouble(Double::doubleValue).sum() / n;
        double sumSq = 0;
        for (double x : v) sumSq += (x - mean) * (x - mean);
        double std = Math.sqrt(sumSq / (n - 1));
        return new Stat(mean, std, n);
    }
}