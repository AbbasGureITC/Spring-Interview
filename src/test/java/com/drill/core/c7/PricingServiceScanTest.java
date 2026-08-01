package com.drill.core.c7;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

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
