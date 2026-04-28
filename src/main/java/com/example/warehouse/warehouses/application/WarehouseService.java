package com.example.warehouse.warehouses.application;

import com.example.warehouse.location.LocationDefinition;
import com.example.warehouse.location.LocationGateway;
import com.example.warehouse.shared.DomainException;
import com.example.warehouse.warehouses.domain.Warehouse;
import com.example.warehouse.warehouses.domain.WarehouseRepository;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final LocationGateway locationGateway;

    public WarehouseService(WarehouseRepository warehouseRepository, LocationGateway locationGateway) {
        this.warehouseRepository = warehouseRepository;
        this.locationGateway = locationGateway;
    }

    @Transactional
    public Warehouse create(CreateWarehouseCommand command) {
        validateLocationAndCapacityForCreate(command.location(), command.capacity(), command.stock());
        if (warehouseRepository.existsByBusinessUnitCode(command.businessUnitCode())) {
            throw new DomainException(HttpStatus.CONFLICT, "Business unit code already exists");
        }

        Warehouse warehouse = new Warehouse(
                command.businessUnitCode(),
                command.location(),
                command.capacity(),
                command.stock(),
                Instant.now()
        );
        return warehouseRepository.save(warehouse);
    }

    @Transactional
    public Warehouse archive(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "Warehouse not found"));
        if (warehouse.isArchived()) {
            throw new DomainException(HttpStatus.CONFLICT, "Warehouse is already archived");
        }
        warehouse.archive(Instant.now());
        return warehouseRepository.save(warehouse);
    }

    @Transactional
    public Warehouse replace(Long id, ReplaceWarehouseCommand command) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "Warehouse not found"));
        if (!warehouse.getVersion().equals(command.version())) {
            throw new ObjectOptimisticLockingFailureException(Warehouse.class, warehouse.getId());
        }
        if (warehouse.isArchived()) {
            throw new DomainException(HttpStatus.CONFLICT, "Archived warehouses cannot be replaced");
        }
        validateLocationAndCapacityForReplace(warehouse.getId(), command.location(), command.capacity(), command.stock());
        warehouse.replace(command.location(), command.capacity(), command.stock());
        return warehouseRepository.saveAndFlush(warehouse);
    }

    private void validateLocationAndCapacityForCreate(String locationCode, int capacity, int stock) {
        LocationDefinition location = locationGateway.findByCode(locationCode)
                .orElseThrow(() -> new DomainException(HttpStatus.BAD_REQUEST, "Location does not exist"));
        if (warehouseRepository.countByLocationCodeAndArchivedAtIsNull(locationCode) >= location.maxWarehouses()) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Location warehouse limit exceeded");
        }
        if (warehouseRepository.sumActiveCapacityByLocationCode(locationCode) + capacity > location.maxCapacity()) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Location total capacity exceeded");
        }
        validateCapacityAndStock(location, capacity, stock);
    }

    private void validateLocationAndCapacityForReplace(Long warehouseId, String locationCode, int capacity, int stock) {
        LocationDefinition location = locationGateway.findByCode(locationCode)
                .orElseThrow(() -> new DomainException(HttpStatus.BAD_REQUEST, "Location does not exist"));
        if (warehouseRepository.countByLocationCodeAndArchivedAtIsNullAndIdNot(locationCode, warehouseId) >= location.maxWarehouses()) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Location warehouse limit exceeded");
        }
        if (warehouseRepository.sumActiveCapacityByLocationCodeExcludingWarehouseId(locationCode, warehouseId) + capacity > location.maxCapacity()) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Location total capacity exceeded");
        }
        validateCapacityAndStock(location, capacity, stock);
    }

    private void validateCapacityAndStock(LocationDefinition location, int capacity, int stock) {
        if (capacity > location.maxCapacity()) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Capacity exceeds location maximum");
        }
        if (stock > capacity) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Stock cannot exceed capacity");
        }
    }
}
