package com.example.warehouse.stores.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stores")
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int quantityProductsInStock;

    protected Store() {
    }

    public Store(String name, int quantityProductsInStock) {
        this.name = name;
        this.quantityProductsInStock = quantityProductsInStock;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantityProductsInStock() {
        return quantityProductsInStock;
    }

    public void setQuantityProductsInStock(int quantityProductsInStock) {
        this.quantityProductsInStock = quantityProductsInStock;
    }
}
