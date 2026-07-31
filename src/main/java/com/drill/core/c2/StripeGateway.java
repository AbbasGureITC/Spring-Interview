package com.drill.core.c2;

import org.springframework.stereotype.Component;

@Component
public class StripeGateway implements PaymentGateway {

    @Override
    public String authorize(String cardToken, int amountCents) {
        return "stripe:" + cardToken + ":" + amountCents;
    }

    @Override
    public Region supportRegion() {
        return Region.UK;
    }
}