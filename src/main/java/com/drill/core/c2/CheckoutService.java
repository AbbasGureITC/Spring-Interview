package com.drill.core.c2;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

// Fixed: StripeGateway and PaypalGateway both implemented PaymentGateway with no
// @Primary/@Qualifier, so a plain `PaymentGateway` constructor parameter was
// ambiguous and the context failed with NoUniqueBeanDefinitionException at
// startup. Switched to injecting Map<String, PaymentGateway> — Spring
// auto-populates it with every PaymentGateway bean keyed by bean name, so the
// caller picks the provider per-call instead of one fixed default winning
// globally (the @Primary/@Qualifier alternatives). Missing/unknown keys throw
// IllegalArgumentException instead of NPE-ing on a null map lookup.
@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final Map<String, PaymentGateway> gateways;


    public String checkout(String cardToken, int amountCents, String gatewayName) {
        PaymentGateway gateway = gateways.get(gatewayName);
        if(gateway == null){
          throw new IllegalArgumentException("Unknown payment gateway: " + gatewayName);
        }
        return gateway.authorize(cardToken, amountCents);
    }
}