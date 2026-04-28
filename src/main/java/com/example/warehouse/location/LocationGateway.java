package com.example.warehouse.location;

import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class LocationGateway {

    private static final Map<String, LocationDefinition> LOCATIONS = Map.of(
            "ZWOLLE-001", new LocationDefinition("ZWOLLE-001", "Zwolle North", 3, 150),
            "ZWOLLE-002", new LocationDefinition("ZWOLLE-002", "Zwolle South", 2, 100),
            "AMSTERDAM-001", new LocationDefinition("AMSTERDAM-001", "Amsterdam Warehouse District", 4, 300),
            "AMSTERDAM-002", new LocationDefinition("AMSTERDAM-002", "Amsterdam Harbor", 2, 180),
            "TILBURG-001", new LocationDefinition("TILBURG-001", "Tilburg Industrial Zone", 2, 120),
            "HELMOND-001", new LocationDefinition("HELMOND-001", "Helmond Logistics Park", 2, 100),
            "EINDHOVEN-001", new LocationDefinition("EINDHOVEN-001", "Eindhoven Tech Corridor", 3, 200),
            "VETSBY-001", new LocationDefinition("VETSBY-001", "Vetsby Distribution Hub", 1, 80)
    );

    public Optional<LocationDefinition> findByCode(String code) {
        return Optional.ofNullable(LOCATIONS.get(code));
    }
}
