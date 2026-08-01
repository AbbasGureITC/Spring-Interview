package com.drill.core.c7;

import java.math.BigDecimal;

public interface DiscountPolicy {
    BigDecimal apply(BigDecimal amount);
}
