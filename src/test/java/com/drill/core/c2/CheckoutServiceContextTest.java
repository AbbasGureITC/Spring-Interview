package com.drill.core.c2;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutServiceContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(StripeGateway.class, PaypalGateway.class, CheckoutService.class);

    @ParameterizedTest
    @ValueSource(strings = {"stripeGateway" , "paypalGateway"})
    void contextStartsAndCheckoutAuthorizesPayment(String gatewayName) {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            CheckoutService service = context.getBean(CheckoutService.class);
            assertThat(service.checkout("tok_123", 500, gatewayName)).contains("tok_123", "500");
        });
    }
}