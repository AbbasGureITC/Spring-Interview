package com.drill.shared.discount;

import com.drill.core.c7.DiscountPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SeasonalDiscountPolicy implements DiscountPolicy {

    @Override
    public BigDecimal apply(BigDecimal amount) {
        return amount.multiply(new BigDecimal("0.85"));
    }
}
