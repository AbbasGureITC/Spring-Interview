package com.drill.core.c6;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for the C6 drill: {@link OrderService} and
 * {@link InventoryService} used to depend on each other via constructor
 * injection, so neither could be built first - the context failed at
 * startup with {@code BeanCurrentlyInCreationException}. Fixed by removing
 * {@code InventoryService}'s unused dependency back on {@code OrderService},
 * since the relationship was only ever genuinely needed in one direction.
 */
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
