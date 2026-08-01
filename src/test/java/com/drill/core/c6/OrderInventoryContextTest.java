package com.drill.core.c6;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class OrderInventoryContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(OrderService.class, InventoryService.class);

    @Test
    void contextStartsAndPlacesOrder() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            OrderService service = context.getBean(OrderService.class);
            assertThat(service.placeOrder("sku-1")).isEqualTo("confirmed:sku-1");
        });
    }
}
