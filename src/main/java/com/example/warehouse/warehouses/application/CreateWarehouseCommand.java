package com.example.warehouse.warehouses.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateWarehouseCommand(
        @NotBlank String businessUnitCode,
        @NotBlank String location,
        @Min(1) int capacity,
        @Min(0) int stock
) {
}
