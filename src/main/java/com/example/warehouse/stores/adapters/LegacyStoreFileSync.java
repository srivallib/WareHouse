package com.example.warehouse.stores.adapters;

import com.example.warehouse.stores.application.LegacyStoreSyncPort;
import com.example.warehouse.stores.application.StoreStockUpdatedEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LegacyStoreFileSync implements LegacyStoreSyncPort {

    private final Path outputPath;

    public LegacyStoreFileSync(@Value("${legacy.sync.file:#{systemProperties['java.io.tmpdir'] + '/legacy-store-sync.log'}}") String outputPath) {
        this.outputPath = Path.of(outputPath);
    }

    @Override
    public void sync(StoreStockUpdatedEvent event) {
        try {
            Files.writeString(
                    outputPath,
                    event.storeId() + "," + event.storeName() + "," + event.quantityProductsInStock() + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to sync legacy store system", exception);
        }
    }
}
