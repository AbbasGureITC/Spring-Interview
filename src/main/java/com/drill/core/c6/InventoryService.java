package com.drill.core.c6;

import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final OrderService orderService;

    public InventoryService(OrderService orderService) {
        this.orderService = orderService;
    }

    public boolean reserve(String sku) {
        return true;
    }
}
