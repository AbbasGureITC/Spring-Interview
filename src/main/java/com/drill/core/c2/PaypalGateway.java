package com.drill.core.c2;

import org.springframework.stereotype.Component;

@Component
public class PaypalGateway implements PaymentGateway {

    @Override
    public String authorize(String cardToken, int amountCents) {
        return "paypal:" + cardToken + ":" + amountCents;
    }

    @Override
    public Region supportRegion() {
        return Region.SOM;
    }
}