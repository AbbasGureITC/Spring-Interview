package com.drill.core.c2;

public interface PaymentGateway {
    String authorize(String cardToken, int amountCents);
    Region supportRegion();
}