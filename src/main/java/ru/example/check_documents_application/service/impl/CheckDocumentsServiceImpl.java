package ru.example.check_documents_application.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.example.check_documents_application.dto.*;
import ru.example.check_documents_application.exception.DocumentNotFoundException;
import ru.example.check_documents_application.exception.VerificationReportNotFoundException;
import ru.example.check_documents_application.exception.VerifyJobNotPending;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class CheckDocumentsServiceImpl {
    @Autowired
    private final DocumentService documentService;
    @Autowired
    private final VerificationReportService verificationReportService;
    @Autowired
    private final VerificationJobService verificationJobService;
    @Autowired
    private final MinioClient minioClient;
    @Autowired
    private final KafkaProducerService kafkaProducerService;

    private final WebClient webClient;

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
        //        List<CheckResult> checkResultList = new ArrayList<>();
//        for (CryptoProCheckDocumentResponse.DocumentResult elem : response.results) {
//            for (CryptoProCheckDocumentResponse.VerificationDetail detail : elem.verificationResults) {
//                checkResultList.add(new CheckResult(elem.signedDocumentName, detail.message));
//            }
//        }
        return objectMapper.readValue(cryptoProResponse, CryptoProCheckDocumentResponse.class);
    }

    public VerificationReportResponse getVerificationReport(String documentId){
        VerificationReportResponse verificationReportResponse = new VerificationReportResponse();
        Optional<Document> optionalDocument = documentService.findById(documentId);
        if (optionalDocument.isEmpty()) {
            throw new DocumentNotFoundException("Document not found with id");
        }
        Document document = optionalDocument.get();
        Optional<ru.example.check_documents_application.model.VerificationReport> optionalVerifyReport =
                verificationReportService.findByDocumentId(UUID.fromString(documentId));
        if (optionalVerifyReport.isEmpty()) {
            throw new VerificationReportNotFoundException("Verification report not found");
        }
        ru.example.check_documents_application.model.VerificationReport verificationReport = optionalVerifyReport.get();
        verificationReportResponse.setDocumentId(document.getId());
        verificationReportResponse.setId(verificationReport.getId());
        verificationReportResponse.setJobId(document.getJob().getId());
        verificationReportResponse.setStatus(verificationReport.getStatus());

        verificationReportResponse.setCryptoproResponse(verificationReport.getCryptoproResponse());
        verificationReportResponse.setCreatedAt(verificationReport.getCreatedAt());
        return verificationReportResponse;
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

    public JobIdResponse sendVerificationJobToKafka(DocumentIdRequest documentIds) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<String> jobIds = new ArrayList<>();
        for (String elem : documentIds.getDocument_ids()) {
            Optional<Document> optionalDocument = documentService.findById(elem);
            if (optionalDocument.isEmpty()) {
                throw new DocumentNotFoundException("Document not found");
            }
            Document document = optionalDocument.get();
            try (InputStream stream =
                         minioClient.getObject(GetObjectArgs
                                 .builder()
                                 .bucket("user1" + document.getUser().getId().toString())
                                 .object(document.getId() + ".xml")
                                 .build())) {
                kafkaProducerService.sendVerificationTask(document.getId().toString(), stream.readAllBytes(),
                        document.getOriginalName());
                if (!document.getJob().getStatus().equals("pending")) {
                    throw new VerifyJobNotPending();
                }
                VerificationJob newVerifyJob = document.getJob();
                newVerifyJob.setStatus("processing");
                newVerifyJob.setStartedAt(LocalDateTime.now());
                verificationJobService.update(newVerifyJob, document.getUser());
                jobIds.add(newVerifyJob.getId().toString());
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }
        return new JobIdResponse(jobIds);
    }
}
