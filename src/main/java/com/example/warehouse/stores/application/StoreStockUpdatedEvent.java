package com.example.warehouse.stores.application;

public record StoreStockUpdatedEvent(Long storeId, String storeName, int quantityProductsInStock) {
}
