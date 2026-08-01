package com.drill.core.c7;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for the C7 drill: {@code SeasonalDiscountPolicy} used to
 * live in {@code com.drill.shared.discount}, a sibling package outside
 * {@code com.drill.core.c7}, so it was never picked up by component
 * scanning and {@link PricingService}'s {@code DiscountPolicy} dependency
 * couldn't resolve.
 *
 * <p>Uses a real {@code @ComponentScan} (unlike C1-C6's plain
 * {@code withUserConfiguration(...)} explicit registration) because the bug
 * itself is about scan reachability - explicitly registering classes by name
 * would sidestep the exact thing being tested. The scan is scoped to
 * {@code com.drill.core.c7} only, rather than the real app's full
 * {@code com.drill} root, so this test stays isolated from every other
 * drill's beans.
 */
class PricingServiceScanTest {

    @Configuration
    @ComponentScan(basePackages = "com.drill.core.c7")
    static class ScanConfig {
    }

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(ScanConfig.class);

    @Test
    void contextStartsAndAppliesSeasonalDiscount() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            PricingService service = context.getBean(PricingService.class);
            assertThat(service.priceAfterDiscount(new BigDecimal("100"))).isEqualByComparingTo("85.00");
        });
    }
}
