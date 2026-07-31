package com.drill.core.c2;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

// Region-aware follow-on to the original ambiguous-bean fix: StripeGateway and
// PaypalGateway each declare which Region they serve via
// PaymentGateway#supportRegion(), and PaymentGatewayConfig builds a
// Map<Region, PaymentGateway> from every gateway bean, keyed by that region
// (see PaymentGatewayConfig for how). CheckoutService no longer takes a raw
// String/bean-name — the caller supplies a Region, and the system resolves
// which gateway handles it, rather than the caller naming a specific provider.
// A region with no registered gateway (currently US, KE) throws
// IllegalArgumentException instead of NPE-ing on a null map lookup.
@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final Map<Region, PaymentGateway> gateways;

    public String checkout(String cardToken, int amountCents, Region region) {
        PaymentGateway gateway = gateways.get(region);
        if(gateway == null){
          throw new IllegalArgumentException("Unknown payment gateway: " + region);
        }
        return gateway.authorize(cardToken, amountCents);
    }
}