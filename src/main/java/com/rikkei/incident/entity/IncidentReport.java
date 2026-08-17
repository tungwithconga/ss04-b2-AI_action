package com.rikkei.incident.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "incident_reports")
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_name", nullable = false, length = 100)
    private String driverName;

    @Column(name = "vehicle_code", nullable = false, length = 30)
    private String vehicleCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "incident_type", nullable = false, length = 40)
    private IncidentType incidentType;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    protected IncidentReport() {
        // Required by JPA/Hibernate.
    }

    public IncidentReport(
            String driverName,
            String vehicleCode,
            IncidentType incidentType,
            String description,
            String location,
            Severity severity,
            LocalDateTime reportedAt
    ) {
        this.driverName = requireText(driverName, "driverName");
        this.vehicleCode = requireText(vehicleCode, "vehicleCode");
        this.incidentType = requireNonNull(incidentType, "incidentType");
        this.description = requireText(description, "description");
        this.location = requireText(location, "location");
        this.severity = requireNonNull(severity, "severity");
        this.reportedAt = requireNonNull(reportedAt, "reportedAt");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
        return value;
    }

    public Long getId() {
        return id;
    }

    public String getDriverName() {
        return driverName;
    }

    public String getVehicleCode() {
        return vehicleCode;
    }

    public IncidentType getIncidentType() {
        return incidentType;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public Severity getSeverity() {
        return severity;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public enum IncidentType {
        ACCIDENT,
        DELIVERY_DELAY,
        VEHICLE_BREAKDOWN,
        LOST_CARGO,
        OTHER
    }

    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
