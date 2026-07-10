package com.can_service.can_services.services;

import com.can_service.can_services.entity.Anomaly;
import com.can_service.can_services.entity.VehicleDaily;
import com.can_service.can_services.repository.AnomalyRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AnomalyDetectionService {


    private final AnomalyRepository anomalyRepository ;

    public AnomalyDetectionService(AnomalyRepository anomalyRepository) {
        this.anomalyRepository = anomalyRepository;
    }



    public List<Anomaly> detectAll(List<VehicleDaily> rows, double z) {
        FleetStats st = FleetStats.compute(rows);
        List<Anomaly> result = new ArrayList<>();
        result.addAll(ehGhost(rows));
        result.addAll(pfcLow(rows, st, z));
        result.addAll(zeroEhFuel(rows));
        result.addAll(highEh(rows, st, z));
        result.addAll(zeroDistRunning(rows));
        result.addAll(fpkmHigh(rows, st, z));
        result.addAll(fpkmLow(rows, st, z));
        result.addAll(implausibleSpeed(rows));
        result.addAll(highFuelTotal(rows, st, z));
        anomalyRepository.saveAll(result);
        return result;
    }

    // builds an Anomaly by copying the vehicle-day fields, then tagging it
    private Anomaly flag(VehicleDaily r, String type, String reason,
                         Double pfcZ, Double ehZ, Double fpkmZ, Double fuelZ) {
        Anomaly a = new Anomaly();
        a.setDate(r.getDate());
        a.setVehicle(r.getVehicle());
        a.setEngineHours(r.getEngineHours());
        a.setFuelUsedMl(r.getFuelUsedMl());
        a.setDistanceM(r.getDistanceM());
        a.setDurationHrs(r.getDurationHrs());
        a.setPfc(r.getPfc());
        a.setFuelPerKm(r.getFuelPerKm());
        a.setDistPerEh(r.getDistPerEh());
        a.setSegments(r.getSegments());
        a.setAnomalyType(type);
        a.setAnomalyReason(reason);
        a.setPfcZ(pfcZ);
        a.setEhZ(ehZ);
        a.setFuelPerKmZ(fpkmZ);
        a.setFuelTotalZ(fuelZ);
        return a;
    }

    //  4 simple threshold detectors

    private List<Anomaly> ehGhost(List<VehicleDaily> rows) {
        List<Anomaly> out = new ArrayList<>();
        for (VehicleDaily r : rows)
            if (r.getEngineHours() > 24.0)
                out.add(flag(r, "eh_ghost",
                        "Engine hours " + r.getEngineHours() + " exceeds 24h in one day",
                        null, null, null, null));
        return out;
    }

    private List<Anomaly> zeroEhFuel(List<VehicleDaily> rows) {
        List<Anomaly> out = new ArrayList<>();
        for (VehicleDaily r : rows)
            if (r.getEngineHours() == 0 && r.getFuelUsedMl() > 0)
                out.add(flag(r, "zero_eh_fuel",
                        "Fuel " + r.getFuelUsedMl() + " mL used but engine hours = 0",
                        null, null, null, null));
        return out;
    }

    private List<Anomaly> zeroDistRunning(List<VehicleDaily> rows) {
        List<Anomaly> out = new ArrayList<>();
        for (VehicleDaily r : rows)
            if (r.getDistanceM() == 0 && r.getEngineHours() > 0
                    && r.getFuelUsedMl() > 0 && r.getEngineHours() < 24.0)
                out.add(flag(r, "zero_dist_running",
                        "Distance 0 but engine ran " + r.getEngineHours()
                                + "h using " + r.getFuelUsedMl() + " mL",
                        null, null, null, null));
        return out;
    }

    private List<Anomaly> implausibleSpeed(List<VehicleDaily> rows) {
        List<Anomaly> out = new ArrayList<>();
        for (VehicleDaily r : rows)
            if (r.getDistPerEh() != null && r.getDistanceM() >= 1000
                    && r.getEngineHours() < 24.0 && r.getDistPerEh() > 120000) {
                double kmh = r.getDistPerEh() / 1000.0;
                out.add(flag(r, "implausible_speed",
                        "Distance/EH = " + kmh + " km/h exceeds 120 km/h",
                        null, null, null, null));
            }
        return out;
    }

    //  5 z-score detectors

    private List<Anomaly> pfcLow(List<VehicleDaily> rows, FleetStats st, double z) {
        List<Anomaly> out = new ArrayList<>();
        double mean = st.pfc.mean(), std = st.pfc.std();
        for (VehicleDaily r : rows) {
            if (r.getPfc() == null || r.getEngineHours() >= 24.0 || std == 0) continue;
            double zv = (r.getPfc() - mean) / std;
            if (zv < -z)
                out.add(flag(r, "pfc_low",
                        "PFC " + r.getPfc() + " is " + round(zv) + " sigma below mean",
                        round(zv), null, null, null));
        }
        return out;
    }

    private List<Anomaly> highEh(List<VehicleDaily> rows, FleetStats st, double z) {
        List<Anomaly> out = new ArrayList<>();
        double mean = st.eh.mean(), std = st.eh.std();
        for (VehicleDaily r : rows) {
            if (r.getEngineHours() >= 24.0 || std == 0) continue;
            double zv = (r.getEngineHours() - mean) / std;
            if (zv > z)
                out.add(flag(r, "high_eh",
                        "Engine hours " + r.getEngineHours() + " is " + round(zv) + " sigma above mean",
                        null, round(zv), null, null));
        }
        return out;
    }

    private List<Anomaly> fpkmHigh(List<VehicleDaily> rows, FleetStats st, double z) {
        List<Anomaly> out = new ArrayList<>();
        double mean = st.fuelPerKm.mean(), std = st.fuelPerKm.std();
        for (VehicleDaily r : rows) {
            if (r.getFuelPerKm() == null || r.getEngineHours() >= 24.0 || std == 0) continue;
            double zv = (r.getFuelPerKm() - mean) / std;
            if (zv > z)
                out.add(flag(r, "fuel_per_km_high",
                        "Fuel/km " + r.getFuelPerKm() + " is " + round(zv) + " sigma above mean",
                        null, null, round(zv), null));
        }
        return out;
    }

    private List<Anomaly> fpkmLow(List<VehicleDaily> rows, FleetStats st, double z) {
        List<Anomaly> out = new ArrayList<>();
        double mean = st.fuelPerKm.mean(), std = st.fuelPerKm.std();
        for (VehicleDaily r : rows) {
            if (r.getFuelPerKm() == null || r.getEngineHours() >= 24.0 || std == 0) continue;
            double zv = (r.getFuelPerKm() - mean) / std;
            if (zv < -z)
                out.add(flag(r, "fuel_per_km_low",
                        "Fuel/km " + r.getFuelPerKm() + " is " + round(zv) + " sigma below mean",
                        null, null, round(zv), null));
        }
        return out;
    }

    private List<Anomaly> highFuelTotal(List<VehicleDaily> rows, FleetStats st, double z) {
        List<Anomaly> out = new ArrayList<>();
        double mean = st.fuel.mean(), std = st.fuel.std();
        for (VehicleDaily r : rows) {
            if (r.getFuelUsedMl() == 0 || r.getEngineHours() >= 24.0) continue;
            Double zv = std != 0 ? (r.getFuelUsedMl() - mean) / std : null;
            boolean zHit = zv != null && zv > z;
            boolean threshHit = r.getFuelUsedMl() > 500000;
            if (zHit || threshHit)
                out.add(flag(r, "high_fuel_total",
                        "Total fuel " + r.getFuelUsedMl() + " mL is high",
                        null, null, null, zv == null ? null : round(zv)));
        }
        return out;
    }

    private static Double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;  // rounding it off to 3 decimal places
    }
}