package ru.example.check_documents_application.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient webClient() {
        HttpClient httpClient = HttpClient
                .create();
        WebClient webClient = WebClient.builder()
                .baseUrl("https://dss.cryptopro.ru/verify/rest/api/")
                .build();
        return webClient;
    }
}