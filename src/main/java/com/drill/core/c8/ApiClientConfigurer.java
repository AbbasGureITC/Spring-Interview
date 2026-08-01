// C8 bug's original cause - kept commented out (not deleted) as a reference.
// See ApiClient's Javadoc for the full bug/fix explanation. This class's
// entire job was reaching into ApiClient after construction to set its key
// via a plain setter, called from this class's own @PostConstruct. That can
// never run before ApiClient's own @PostConstruct, because Spring cannot
// construct THIS class until ApiClient (its constructor dependency) is fully
// built - including ApiClient's own @PostConstruct already having executed.
// Once ApiClient took the key directly via @Value on its constructor
// instead, this class had nothing left to do and was removed entirely
// rather than "fixed" - there was no working version of this design once the
// real fix was in place.
//
//package com.drill.core.c8;
//
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class ApiClientConfigurer {
//    private final ApiClient apiClient;
//
//    @PostConstruct
//    void configure() {
//        apiClient.setApiKey("secret-key-123");
//    }
//}
