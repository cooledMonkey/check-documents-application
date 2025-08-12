package ru.example.check_documents_application.service.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.file.Path;
import java.nio.file.Paths;


@Service
public class CheckDocumentsServiceImpl {
    private final WebClient webClient;

    private final Path root = Paths.get("signatures/package");

    public CheckDocumentsServiceImpl(WebClient smsClient) {
        this.webClient = smsClient;
    }

    public ResponseEntity<String> getPolicy(){
        return ResponseEntity.ok(webClient.get()
                .uri("/policy")
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(e -> Mono.empty())
                .block());
    }

    public Mono<String> sendSms(MultipartFile[] multipartFile) {
        MultipartBodyBuilder mbb = new MultipartBodyBuilder();
        for(MultipartFile mf: multipartFile){
            mbb.part("document", mf.getResource());
        }
        return webClient.post()
                .uri("signatures/package")
                .body(BodyInserters.fromMultipartData(mbb.build()))
                .retrieve()
                .bodyToMono(String.class);
    }
}
