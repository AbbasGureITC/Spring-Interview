package com.drill.core.c7;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

// See SeasonalDiscountPolicy's Javadoc (com.drill.core.c7.discount) for the
// C7 bug/fix - this class and DiscountPolicy were always correctly placed;
// the bug was the implementation living outside the scanned package tree.
@Service
@RequiredArgsConstructor
public class PricingService {

    private final DiscountPolicy discountPolicy;

    public BigDecimal priceAfterDiscount(BigDecimal amount) {
        return discountPolicy.apply(amount);
    }
}
