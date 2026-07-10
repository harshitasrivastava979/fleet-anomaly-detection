package com.can_service.can_services;

import com.can_service.can_services.entity.Anomaly;
import com.can_service.can_services.repository.AnomalyRepository;
import com.can_service.can_services.services.AggregationService;
import com.can_service.can_services.services.AnomalyDetectionService;
import com.can_service.can_services.services.FleetStats;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.stream.Collectors;

@SpringBootApplication
public class CanServicesApplication {

		public static void main(String[] args) {
			SpringApplication.run(CanServicesApplication.class, args);
		}

		@Bean
		CommandLineRunner test(AggregationService agg,
							   AnomalyDetectionService det,
							   AnomalyRepository repo) {
			return args -> {
				String date = "2026-06-14";

				// 1. aggregate
				var rows = agg.vehicleDailies(date);
				System.out.println("VEHICLES: " + rows.size());

				// 2. detect
				var anomalies = det.detectAll(rows, 2.0);
				System.out.println("TOTAL ANOMALIES: " + anomalies.size());

			};
		}

}
