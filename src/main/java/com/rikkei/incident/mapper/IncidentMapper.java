package com.rikkei.incident.mapper;

import com.rikkei.incident.dto.IncidentExtraction;
import com.rikkei.incident.entity.IncidentReport;

import java.time.LocalDateTime;
import java.util.Locale;

public final class IncidentMapper {

    private IncidentMapper() {
    }

    public static IncidentReport toEntity(IncidentExtraction extraction) {
        if (extraction == null) {
            throw new IllegalArgumentException("AI extraction must not be null");
        }

        return new IncidentReport(
                requireText(extraction.driverName(), "driverName"),
                normalizeVehicleCode(extraction.vehicleCode()),
                parseIncidentType(extraction.incidentType()),
                requireText(extraction.description(), "description"),
                requireText(extraction.location(), "location"),
                parseSeverity(extraction.severity()),
                LocalDateTime.now()
        );
    }

    private static String normalizeVehicleCode(String value) {
        return requireText(value, "vehicleCode")
                .toUpperCase(Locale.ROOT)
                .replace(" ", "");
    }

    private static IncidentReport.IncidentType parseIncidentType(String raw) {
        String value = requireText(raw, "incidentType")
                .toUpperCase(Locale.ROOT)
                .replace(' ', '_');

        try {
            return IncidentReport.IncidentType.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return IncidentReport.IncidentType.OTHER;
        }
    }

    private static IncidentReport.Severity parseSeverity(String raw) {
        String value = requireText(raw, "severity").toUpperCase(Locale.ROOT);

        try {
            return IncidentReport.Severity.valueOf(value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported severity: " + raw, ex);
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("AI field '" + field + "' must not be blank");
        }
        return value.trim();
    }
}
