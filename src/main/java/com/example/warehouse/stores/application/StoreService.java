package com.example.warehouse.stores.application;

import com.example.warehouse.shared.DomainException;
import com.example.warehouse.stores.domain.Store;
import com.example.warehouse.stores.domain.StoreRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreService {

    private final StoreRepository storeRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public StoreService(StoreRepository storeRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.storeRepository = storeRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public Store create(String name, int stock) {
        return storeRepository.save(new Store(name, stock));
    }

    @Transactional
    public Store updateStock(Long storeId, int stock, boolean failAfterPublish) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "Store not found"));
        store.setQuantityProductsInStock(stock);
        applicationEventPublisher.publishEvent(
                new StoreStockUpdatedEvent(store.getId(), store.getName(), store.getQuantityProductsInStock())
        );
        if (failAfterPublish) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "Simulated transaction failure");
        }
        return store;
    }
}
