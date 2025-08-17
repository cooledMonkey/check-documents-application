package ru.example.check_documents_application.controller;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.example.check_documents_application.dto.DocumentIdRequest;
import ru.example.check_documents_application.dto.JobIdResponse;
import ru.example.check_documents_application.dto.JobStatusResponse;
import ru.example.check_documents_application.exception.DocumentNotFoundException;
import ru.example.check_documents_application.exception.VerificationJobNotFoundException;
import ru.example.check_documents_application.exception.VerifyJobNotPending;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.*;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "Взаимодействие с задачами проверки")
@RequestMapping("/v1/jobs")
@RequiredArgsConstructor
public class JobController {
    @Autowired
    private final CheckDocumentsServiceImpl serviceCryptoPro;
    @Autowired
    private final KafkaProducerService kafkaProducerService;
    @Autowired
    private final DocumentService documentService;
    @Autowired
    private final VerificationJobService verificationJobService;
    @Autowired
    private final MinioClient minioClient;

    @PostMapping(value = "")
    @Operation(summary = "Запуск проверки документов")
    ResponseEntity<JobIdResponse> checkFiles(@RequestBody DocumentIdRequest documentIds) throws IOException, ServerException,
            InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {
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
        return ResponseEntity.ok(new JobIdResponse(jobIds));
    }

    @GetMapping(value = "/{job_id}")
    @Operation(summary = "Проверка статуса задачи")
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable String job_id){
        Optional<VerificationJob> optionalVerificationJob = verificationJobService.findById(job_id);
        if(optionalVerificationJob.isEmpty()){
            throw new VerificationJobNotFoundException("Verification job not found exception");
        }
        VerificationJob verificationJob = optionalVerificationJob.get();
        return ResponseEntity.ok(new JobStatusResponse(job_id, verificationJob.getStatus(),
                verificationJob.getRetryCount(), 3));
    }
}
