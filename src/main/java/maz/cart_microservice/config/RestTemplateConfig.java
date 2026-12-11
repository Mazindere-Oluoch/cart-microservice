package maz.cart_microservice.config;

import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;


@Configuration // tells Spring 2 scan a class for @Bean methods at startup and ensure that any
// beans created inside it are properly shared as (singletons.)-> only one shared instance of a bean
public class RestTemplateConfig {
    //NB: User MS and Item MS don't need this unless they also need to call another service.

    @Bean //Makes the RestTemplate available to Spring's application context.
    @LoadBalanced //tells Spring 2 use a load-balancing interceptor when making requests
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
}
