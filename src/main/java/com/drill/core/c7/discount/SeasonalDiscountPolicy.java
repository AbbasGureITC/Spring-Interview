package com.drill.core.c7.discount;

import com.drill.core.c7.DiscountPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Bug: this class used to live in {@code com.drill.shared.discount} - a
 * sibling package of {@code com.drill.core.c7}, not a sub-package of it. The
 * {@code @ComponentScan(basePackages = "com.drill.core.c7")} driving this
 * feature's context only scans that package and whatever lives underneath
 * it, so Spring never discovered this class at all - it wasn't "found and
 * rejected" as a {@link DiscountPolicy} candidate, it was never looked at in
 * the first place.
 *
 * <p>The key distinction that made this bug hard to spot by reading code:
 * "this class correctly implements {@code DiscountPolicy}" is a compile-time,
 * Java-language fact, checked by the compiler regardless of package
 * location. "Spring's container knows this bean exists" is a completely
 * separate, runtime, scan-dependent fact. The two can silently diverge -
 * nothing about the mismatch shows up as a compiler error or a warning; the
 * only symptom is {@code PricingService}'s constructor injection finding
 * zero candidates at context-startup time ({@code NoSuchBeanDefinitionException}),
 * which in production surfaced days later as "the seasonal discount isn't
 * applying," not as an obvious code-review catch.
 *
 * <p>Fix: moved this class from {@code com.drill.shared.discount} into
 * {@code com.drill.core.c7.discount} - a genuine sub-package of the scanned
 * root, which the existing {@code @ComponentScan} picks up automatically
 * (component scanning is recursive by default: naming a package includes
 * everything nested underneath it, not just classes sitting directly inside
 * it). No {@code @Bean} method, no widened scan, no interface changes were
 * needed - the file just needed to physically live under the package tree
 * that was actually being scanned.
 */
@Component
public class SeasonalDiscountPolicy implements DiscountPolicy {

    @Override
    public BigDecimal apply(BigDecimal amount) {
        return amount.multiply(new BigDecimal("0.85"));
    }
}
