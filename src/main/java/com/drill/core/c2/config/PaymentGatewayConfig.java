package com.drill.core.c2.config;

import com.drill.core.c2.PaymentGateway;
import com.drill.core.c2.Region;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Builds the region-keyed lookup CheckoutService depends on: Spring hands us
// every PaymentGateway bean as a List, and we collect it into a Map keyed by
// each gateway's own supportRegion() rather than relying on Spring's
// auto-populated bean-name-keyed Map (the earlier approach), since a bean name
// has nothing to do with which region a gateway actually serves.
@Configuration
public class PaymentGatewayConfig {

    @Bean
    Map<Region, PaymentGateway> gateways (List<PaymentGateway> gatewayList){

        return gatewayList.stream()
                .collect(Collectors.toMap(PaymentGateway::supportRegion, p -> p));
    }
}
