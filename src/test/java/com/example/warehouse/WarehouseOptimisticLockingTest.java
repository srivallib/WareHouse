package com.example.warehouse;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.warehouse.warehouses.application.CreateWarehouseCommand;
import com.example.warehouse.warehouses.application.ReplaceWarehouseCommand;
import com.example.warehouse.warehouses.application.WarehouseService;
import com.example.warehouse.warehouses.domain.Warehouse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@SpringBootTest
class WarehouseOptimisticLockingTest {

    @Autowired
    private WarehouseService warehouseService;

    @Test
    void replaceRejectsStaleVersion() {
        Warehouse warehouse = warehouseService.create(new CreateWarehouseCommand("WH-LOCK-1", "AMSTERDAM-001", 50, 10));

        warehouseService.replace(
                warehouse.getId(),
                new ReplaceWarehouseCommand("AMSTERDAM-002", 40, 10, warehouse.getVersion())
        );

        assertThatThrownBy(() -> warehouseService.replace(
                warehouse.getId(),
                new ReplaceWarehouseCommand("TILBURG-001", 30, 10, warehouse.getVersion())
        )).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
