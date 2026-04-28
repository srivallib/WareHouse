package com.example.warehouse;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.warehouse.warehouses.application.CreateWarehouseCommand;
import com.example.warehouse.warehouses.application.ReplaceWarehouseCommand;
import com.example.warehouse.warehouses.application.WarehouseService;
import com.example.warehouse.warehouses.domain.Warehouse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

@SpringBootTest
class WarehouseValidationTest {

    @Autowired
    private WarehouseService warehouseService;

    @Test
    void createRejectsInvalidLocation() {
        try {
            warehouseService.create(new CreateWarehouseCommand("WH-001", "UNKNOWN", 10, 1));
        } catch (Exception exception) {
            assertThat(exception).hasMessageContaining("Location does not exist");
            return;
        }
        throw new AssertionError("Expected validation failure");
    }

    @Test
    void replaceRejectsStockAboveCapacity() {
        Warehouse warehouse = warehouseService.create(new CreateWarehouseCommand("WH-002", "AMSTERDAM-001", 50, 10));

        try {
            warehouseService.replace(warehouse.getId(), new ReplaceWarehouseCommand("AMSTERDAM-001", 20, 21, warehouse.getVersion()));
        } catch (Exception exception) {
            assertThat(exception).hasMessageContaining("Stock cannot exceed capacity");
            return;
        }
        throw new AssertionError("Expected validation failure");
    }

    @Test
    void archiveSetsTimestamp() {
        Warehouse warehouse = warehouseService.create(new CreateWarehouseCommand("WH-003", "AMSTERDAM-001", 50, 10));

        Warehouse archived = warehouseService.archive(warehouse.getId());

        assertThat(archived.getArchivedAt()).isNotNull();
        assertThat(archived.isArchived()).isTrue();
    }

    @Test
    void createRejectsLocationTotalCapacityOverflow() {
        warehouseService.create(new CreateWarehouseCommand("WH-004", "AMSTERDAM-001", 300, 10));

        try {
            warehouseService.create(new CreateWarehouseCommand("WH-005", "AMSTERDAM-001", 1, 0));
        } catch (Exception exception) {
            assertThat(exception).hasMessageContaining("Location total capacity exceeded");
            return;
        }
        throw new AssertionError("Expected validation failure");
    }
}
