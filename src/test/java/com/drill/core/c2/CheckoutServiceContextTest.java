package com.drill.core.c2;

import com.drill.core.c2.config.PaymentGatewayConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Uses ApplicationContextRunner instead of @SpringBootTest so the context only
// ever contains this drill's four beans (StripeGateway, PaypalGateway,
// CheckoutService, PaymentGatewayConfig) - a full @SpringBootTest would scan
// the whole com.drill tree and pull in every other drill's beans too, which
// would make an ambiguous-bean-style failure here bleed into unrelated tests.
class CheckoutServiceContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(StripeGateway.class, PaypalGateway.class, CheckoutService.class, PaymentGatewayConfig.class);

    // Regions with a registered gateway (Stripe -> UK, Paypal -> SOM): context
    // must start cleanly and checkout must return the authorizing gateway's
    // result for each.
    @ParameterizedTest
    @ValueSource(strings = {"UK" , "SOM"})
    void contextStartsAndCheckoutAuthorizesPayment(Region region) {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            CheckoutService service = context.getBean(CheckoutService.class);
            assertThat(service.checkout("tok_123", 500, region)).contains("tok_123", "500");
        });
    }

    // Regions with no registered gateway (US, KE): checkout must fail with a
    // clean IllegalArgumentException, not a NullPointerException from an
    // unchecked map lookup.
    @ParameterizedTest
    @ValueSource(strings = { "US" , "KE"})
    void contextStartsAndCheckoutCatchesRegionsNotFound(Region region) {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            CheckoutService service = context.getBean(CheckoutService.class);
            assertThatThrownBy(() -> service.checkout("tok_123", 500, region))
                    .isInstanceOf(IllegalArgumentException.class);
        });
    }

    // @EnumSource, unlike @ValueSource, iterates every constant of the enum
    // automatically (UK, US, KE, SOM) - no string literals to keep in sync by
    // hand if Region ever gains/loses a value. Runs across the whole domain in
    // one sweep: mapped regions must succeed, unmapped regions must fail with
    // IllegalArgumentException specifically - nothing else is allowed to leak
    // out (e.g. a raw NullPointerException would fail this test too).
    private static final Set<Region> MAPPED_REGIONS = Set.of(Region.UK, Region.SOM);

    @ParameterizedTest
    @EnumSource(Region.class)
    void checkoutEitherSucceedsOrCleanlyRejectsEveryRegion(Region region) {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            CheckoutService service = context.getBean(CheckoutService.class);

            if (MAPPED_REGIONS.contains(region)) {
                assertThat(service.checkout("tok_123", 500, region)).contains("tok_123", "500");
            } else {
                assertThatThrownBy(() -> service.checkout("tok_123", 500, region))
                        .isInstanceOf(IllegalArgumentException.class);
            }
        });
    }
}