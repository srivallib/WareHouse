package com.example.warehouse.warehouses.adapters;

import com.example.warehouse.warehouses.application.CreateWarehouseCommand;
import com.example.warehouse.warehouses.application.ReplaceWarehouseCommand;
import com.example.warehouse.warehouses.application.WarehouseService;
import com.example.warehouse.warehouses.domain.Warehouse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/warehouse")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Warehouse create(@Valid @RequestBody CreateWarehouseCommand command) {
        return warehouseService.create(command);
    }

    @PatchMapping("/{id}/archive")
    public Warehouse archive(@PathVariable Long id) {
        return warehouseService.archive(id);
    }

    @PutMapping("/{id}")
    public Warehouse replace(@PathVariable Long id, @Valid @RequestBody ReplaceWarehouseCommand command) {
        return warehouseService.replace(id, command);
    }
}
