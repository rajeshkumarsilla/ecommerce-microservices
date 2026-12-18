package com.ecommerce.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    //@Bean
   //@LoadBalanced
    //public RestClient.Builder restClientBuilder(ClientHttpRequestInterceptor oauth2RelayInterceptor) {
        //return RestClient.builder()
                //.requestInterceptor(oauth2RelayInterceptor);
    //}
    
    //@Bean
    //@LoadBalanced
    //public RestClient.Builder restClientBuilder() {
        //return RestClient.builder();
   //}
    
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder()
            .requestInterceptor((request, body, execution) -> {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                    String tokenValue = jwtAuth.getToken().getTokenValue();
                    request.getHeaders().set(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValue);
                }
                return execution.execute(request, body);
            });
    }
}