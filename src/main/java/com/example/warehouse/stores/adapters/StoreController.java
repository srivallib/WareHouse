package com.example.warehouse.stores.adapters;

import com.example.warehouse.stores.application.StoreService;
import com.example.warehouse.stores.domain.Store;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/stores")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping
    public Store create(@RequestBody CreateStoreRequest request) {
        return storeService.create(request.name(), request.stock());
    }

    @PatchMapping("/{id}/stock")
    public Store updateStock(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean failAfterPublish,
                             @RequestBody UpdateStoreStockRequest request) {
        return storeService.updateStock(id, request.stock(), failAfterPublish);
    }

    public record CreateStoreRequest(@NotBlank String name, @Min(0) int stock) {
    }

    public record UpdateStoreStockRequest(@Min(0) int stock) {
    }
}
