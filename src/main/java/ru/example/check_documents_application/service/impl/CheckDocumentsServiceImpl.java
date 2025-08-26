package ru.example.check_documents_application.service.impl;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.example.check_documents_application.dto.*;
import ru.example.check_documents_application.exception.*;
import ru.example.check_documents_application.model.*;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;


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
    @Autowired
    private final NotificationService notificationService;
    @Value("${bucket.name.base.minio}")
    String bucketName;

    private final WebClient webClient;

    public ResponseEntity<String> getPolicy() {
        return ResponseEntity.ok(webClient.get()
                .uri("/policy")
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(e -> Mono.empty())
                .block());
    }

    public VerificationReportResponse getVerificationReport(String documentId, User user) {
        VerificationReportResponse verificationReportResponse = new VerificationReportResponse();
        Optional<Document> optionalDocument = documentService.findById(documentId);
        if (optionalDocument.isEmpty()) {
            throw new DocumentNotFoundException("Document not found with id");
        }
        if(!Objects.equals(user.getId(), optionalDocument.get().getUser().getId())){
            throw new AccessDeniedToDocument();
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

    public JobIdResponse sendVerificationJobToKafka(DocumentIdRequest documentIds, User user) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<String> jobIds = new ArrayList<>();
        for (String elem : documentIds.getDocument_ids()) {
            Optional<Document> optionalDocument = documentService.findById(elem);
            if (optionalDocument.isEmpty()) {
                throw new DocumentNotFoundException("Document not found");
            }
            if(!Objects.equals(user.getId(), optionalDocument.get().getUser().getId())){
                throw new AccessDeniedToDocument();
            }
            Document document = optionalDocument.get();
            try (InputStream stream =
                         minioClient.getObject(GetObjectArgs
                                 .builder()
                                 .bucket(bucketName + document.getUser().getId().toString())
                                 .object(document.getId() + ".xml")
                                 .build())) {
                if (!document.getJob().getStatus().equals("pending")) {
                    throw new VerifyJobNotPending();
                }
                kafkaProducerService.sendVerificationTask(document.getId().toString(), stream.readAllBytes(),
                        document.getOriginalName());
                VerificationJob newVerifyJob = document.getJob();
                newVerifyJob.setStatus("processing");
                newVerifyJob.setStartedAt(LocalDateTime.now());
                verificationJobService.update(newVerifyJob, document.getUser());
                jobIds.add(newVerifyJob.getId().toString());
                Notification notification = new Notification();
                notification.setUser(document.getUser());
                notification.setMessage("Документ отправлен на обработку");
                notification.setType("info");
                notification.setIssRead(false);
                notification.setCreatedAt(LocalDateTime.now());
                notification.setRelatedDocumentId(document);
                notificationService.save(notification);
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
                throw e;
            }
        }
        return new JobIdResponse(jobIds);
    }
}
