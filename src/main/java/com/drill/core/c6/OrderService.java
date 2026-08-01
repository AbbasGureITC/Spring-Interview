package com.drill.core.c6;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// See InventoryService's Javadoc for the C6 bug/fix - this class's
// dependency on InventoryService is the direction that was always genuinely
// needed and stayed unchanged; InventoryService's now-removed dependency
// back on this class is what created the circular reference.
@Service
@RequiredArgsConstructor
public class OrderService {

    private final InventoryService inventoryService;

    public String placeOrder(String sku) {
        return inventoryService.reserve(sku) ? "confirmed:" + sku : "rejected:" + sku;
    }
}
