package com.can_service.can_services.repository;

import com.can_service.can_services.entity.Anomaly;
import com.can_service.can_services.exception.AnomalySaveException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;

@Repository
public class AnomalyRepository {

    private final JdbcTemplate jdbc;

    public AnomalyRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String INSERT = """
        INSERT INTO anomaly_summary
        (detection_date, vehicle, engine_hours, fuel_used_ml, distance_m,
         duration_hrs, pfc, fuel_per_km, dist_per_eh, segments,
         anomaly_type, anomaly_reason, pfc_z, eh_z, fuel_per_km_z, fuel_total_z)
        VALUES (CAST(? AS DATE), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT (detection_date, vehicle, anomaly_type)
        DO UPDATE SET
            engine_hours = EXCLUDED.engine_hours,
            fuel_used_ml = EXCLUDED.fuel_used_ml,
            distance_m = EXCLUDED.distance_m,
            duration_hrs = EXCLUDED.duration_hrs,
            pfc = EXCLUDED.pfc,
            fuel_per_km = EXCLUDED.fuel_per_km,
            dist_per_eh = EXCLUDED.dist_per_eh,
            segments = EXCLUDED.segments,
            anomaly_reason = EXCLUDED.anomaly_reason,
            pfc_z = EXCLUDED.pfc_z,
            eh_z = EXCLUDED.eh_z,
            fuel_per_km_z = EXCLUDED.fuel_per_km_z,
            fuel_total_z = EXCLUDED.fuel_total_z
        """;

    public int saveAll(List<Anomaly> anomalies) {
        try {
            jdbc.batchUpdate(INSERT, anomalies, anomalies.size(), (ps, a) -> {
                ps.setString(1, a.getDate());
                ps.setInt(2, a.getVehicle());
                ps.setDouble(3, a.getEngineHours());
                ps.setDouble(4, a.getFuelUsedMl());
                ps.setDouble(5, a.getDistanceM());
                ps.setDouble(6, a.getDurationHrs());
                setDouble(ps, 7, a.getPfc());
                setDouble(ps, 8, a.getFuelPerKm());
                setDouble(ps, 9, a.getDistPerEh());
                ps.setInt(10, a.getSegments());
                ps.setString(11, a.getAnomalyType());
                ps.setString(12, a.getAnomalyReason());
                setDouble(ps, 13, a.getPfcZ());
                setDouble(ps, 14, a.getEhZ());
                setDouble(ps, 15, a.getFuelPerKmZ());
                setDouble(ps, 16, a.getFuelTotalZ());
            });
            return anomalies.size();
        } catch (DataAccessException e) {
            throw new AnomalySaveException("Failed to save anomalies", e);
        }
    }

    private void setDouble(java.sql.PreparedStatement ps, int index, Double value)
            throws java.sql.SQLException {
        if (value == null) {
            ps.setNull(index, Types.DOUBLE);
        } else {
            ps.setDouble(index, value);
        }
    }
}
