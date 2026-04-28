package com.example.warehouse.warehouses.domain;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    boolean existsByBusinessUnitCode(String businessUnitCode);

    Optional<Warehouse> findByBusinessUnitCode(String businessUnitCode);

    long countByLocationCodeAndArchivedAtIsNull(String locationCode);

    @Query("""
            select coalesce(sum(w.capacity), 0)
            from Warehouse w
            where w.locationCode = :locationCode
              and w.archivedAt is null
            """)
    int sumActiveCapacityByLocationCode(@Param("locationCode") String locationCode);

    @Query("""
            select coalesce(sum(w.capacity), 0)
            from Warehouse w
            where w.locationCode = :locationCode
              and w.archivedAt is null
              and w.id <> :warehouseId
            """)
    int sumActiveCapacityByLocationCodeExcludingWarehouseId(@Param("locationCode") String locationCode,
                                                            @Param("warehouseId") Long warehouseId);

    long countByLocationCodeAndArchivedAtIsNullAndIdNot(String locationCode, Long id);
}
