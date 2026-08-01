package com.drill.core.c7;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final DiscountPolicy discountPolicy;

    public BigDecimal priceAfterDiscount(BigDecimal amount) {
        return discountPolicy.apply(amount);
    }
}
