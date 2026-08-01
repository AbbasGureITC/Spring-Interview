package com.drill.core.c6;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final InventoryService inventoryService;

    public OrderService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public String placeOrder(String sku) {
        return inventoryService.reserve(sku) ? "confirmed:" + sku : "rejected:" + sku;
    }
}
