package com.example.warehouse.stores.application;

public interface LegacyStoreSyncPort {

    void sync(StoreStockUpdatedEvent event);
}
