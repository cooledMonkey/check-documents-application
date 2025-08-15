package ru.example.check_documents_application.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.example.check_documents_application.dto.CheckResult;
import ru.example.check_documents_application.dto.CryptoProCheckDocumentResponse;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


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

    public List<CheckResult> checkDocuments(MultipartFile[] multipartFile) throws JsonProcessingException {
        String cryptoProResponse = sendCheckRequestToCryptoPro(multipartFile).block();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        CryptoProCheckDocumentResponse response = objectMapper.readValue(cryptoProResponse, CryptoProCheckDocumentResponse.class);
        List<CheckResult> checkResultList = new ArrayList<>();
        for (CryptoProCheckDocumentResponse.DocumentResult elem : response.results) {
            for (CryptoProCheckDocumentResponse.VerificationDetail detail : elem.verificationResults) {
                checkResultList.add(new CheckResult(elem.signedDocumentName, detail.message));
            }
        }
        return checkResultList;
    }

    public CryptoProCheckDocumentResponse checkDocument(MultipartFile multipartFile) throws JsonProcessingException {
        String cryptoProResponse = sendCheckRequestToCryptoProSingle(multipartFile).block();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        CryptoProCheckDocumentResponse response = objectMapper.readValue(cryptoProResponse, CryptoProCheckDocumentResponse.class);
        List<CheckResult> checkResultList = new ArrayList<>();
        for (CryptoProCheckDocumentResponse.DocumentResult elem : response.results) {
            for (CryptoProCheckDocumentResponse.VerificationDetail detail : elem.verificationResults) {
                checkResultList.add(new CheckResult(elem.signedDocumentName, detail.message));
            }
        }
        return response;
    }

    public Mono<String> sendCheckRequestToCryptoProSingle(MultipartFile multipartFile) {
        MultipartBodyBuilder mbb = new MultipartBodyBuilder();

            mbb.part("document", multipartFile.getResource());

        return webClient.post()
                .uri("signatures/package")
                .body(BodyInserters.fromMultipartData(mbb.build()))
                .retrieve()
                .bodyToMono(String.class);
    }

    public Mono<String> sendCheckRequestToCryptoPro(MultipartFile[] multipartFile) {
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
