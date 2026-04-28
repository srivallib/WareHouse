package com.example.warehouse.stores.application;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class StoreEventObserver {

    private final LegacyStoreSyncPort legacyStoreSyncPort;

    public StoreEventObserver(LegacyStoreSyncPort legacyStoreSyncPort) {
        this.legacyStoreSyncPort = legacyStoreSyncPort;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStoreUpdated(StoreStockUpdatedEvent event) {
        legacyStoreSyncPort.sync(event);
    }
}
