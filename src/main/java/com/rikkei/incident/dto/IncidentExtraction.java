package com.rikkei.incident.dto;

public record IncidentExtraction(
        String driverName,
        String vehicleCode,
        String incidentType,
        String description,
        String location,
        String severity
) {
}
