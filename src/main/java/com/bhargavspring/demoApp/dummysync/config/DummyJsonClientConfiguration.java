package com.bhargavspring.demoApp.dummysync.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Creates the shared HTTP client used to call DummyJSON. */
@Configuration
public class DummyJsonClientConfiguration {
    @Bean
    RestClient dummyJsonRestClient(RestClient.Builder builder, @Value("${dummyjson.api.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}
