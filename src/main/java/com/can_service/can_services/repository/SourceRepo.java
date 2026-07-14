package com.can_service.can_services.repository;

import com.can_service.can_services.entity.RawAggregate;
import com.can_service.can_services.exception.DataFetchException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SourceRepo {

    private final JdbcTemplate jdbc;

    public SourceRepo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SQL = """
            SELECT techvhno                       AS vehicle,
                   SUM(new_enginehours)     AS engine_hours,
                   SUM(new_fuelused)        AS fuel_used,
                   SUM(new_distancecovered) AS distance_m,
                   SUM(timedurationsecs)    AS duration_secs,
                   COUNT(*)                 AS segments
            FROM canfms_maintenance_data
            WHERE calendarday = ?::date
            GROUP BY techvhno
            """;

    public List<RawAggregate> aggregateByVehicle(String date) {
        try {
            return jdbc.query(
                    SQL,
                    (rs, i) -> new RawAggregate(
                            rs.getInt("vehicle"),
                            rs.getDouble("engine_hours"),
                            rs.getDouble("fuel_used"),
                            rs.getDouble("distance_m"),
                            rs.getDouble("duration_secs"),
                            rs.getInt("segments")
                    ),
                    date
            );
        } catch (DataAccessException e) {
            throw new DataFetchException("Failed to fetch data for date: " + date, e);
        }
    }
}
