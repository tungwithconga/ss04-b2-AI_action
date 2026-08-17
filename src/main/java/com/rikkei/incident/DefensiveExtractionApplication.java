package com.rikkei.incident;

import com.rikkei.incident.dto.IncidentExtraction;
import com.rikkei.incident.entity.IncidentReport;
import com.rikkei.incident.mapper.IncidentMapper;
import com.rikkei.incident.repository.IncidentReportRepository;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DefensiveExtractionApplication {

    public static void main(String[] args) {
        SpringApplication.run(DefensiveExtractionApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(IncidentReportRepository repository) {
        return args -> {
            String llmJson = """
                    {
                      "driverName": "Nguyen Van A",
                      "vehicleCode": "29H-12345",
                      "incidentType": "DELIVERY_DELAY",
                      "description": "Xe gặp sự cố lốp trên cao tốc",
                      "location": "Km 25 - Cao tốc",
                      "severity": "MEDIUM"
                    }
                    """;

            BeanOutputConverter<IncidentExtraction> converter =
                    new BeanOutputConverter<>(IncidentExtraction.class);

            IncidentExtraction extraction = converter.convert(llmJson);
            IncidentReport entity = IncidentMapper.toEntity(extraction);

            IncidentReport saved = repository.save(entity);

            System.out.println("IncidentExtraction record initialized successfully: " + extraction);
            System.out.println("IncidentReport entity persisted successfully with id: " + saved.getId());
            System.out.println("Defensive mapping completed successfully.");
        };
    }
}
