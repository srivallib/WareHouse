package com.example.warehouse;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.warehouse.stores.application.StoreService;
import com.example.warehouse.stores.domain.Store;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class StoreEventObserverTest {

    private static final Path syncFile = Path.of(
            System.getProperty("java.io.tmpdir"),
            "legacy-sync-" + UUID.randomUUID() + ".log"
    );

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("legacy.sync.file", () -> syncFile.toString());
    }

    @Autowired
    private StoreService storeService;

    @Test
    void syncRunsOnlyAfterCommit() throws Exception {
        Files.deleteIfExists(syncFile);
        Store store = storeService.create("Main Store", 5);

        storeService.updateStock(store.getId(), 10, false);
        assertThat(Files.readString(syncFile)).contains("Main Store,10");

        try {
            storeService.updateStock(store.getId(), 15, true);
        } catch (Exception ignored) {
        }

        assertThat(Files.readString(syncFile)).doesNotContain("Main Store,15");
    }
}
