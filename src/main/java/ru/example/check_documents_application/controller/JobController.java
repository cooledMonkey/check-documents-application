package ru.example.check_documents_application.controller;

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
import ru.example.check_documents_application.exception.VerificationJobNotFoundException;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.CheckDocumentsServiceImpl;
import ru.example.check_documents_application.service.impl.VerificationJobService;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

@RestController
@Tag(name = "Взаимодействие с задачами проверки")
@RequestMapping("/v1/jobs")
@RequiredArgsConstructor
public class JobController {
    @Autowired
    private final CheckDocumentsServiceImpl serviceCryptoPro;
    @Autowired
    private final VerificationJobService verificationJobService;

    @PostMapping(value = "")
    @Operation(summary = "Запуск проверки документов")
    ResponseEntity<JobIdResponse> checkFiles(@RequestBody DocumentIdRequest documentIds) throws IOException,
            ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return ResponseEntity.ok(serviceCryptoPro.sendVerificationJobToKafka(documentIds));
    }

    @GetMapping(value = "/{job_id}")
    @Operation(summary = "Проверка статуса задачи")
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable String job_id) {
        Optional<VerificationJob> optionalVerificationJob = verificationJobService.findById(job_id);
        if (optionalVerificationJob.isEmpty()) {
            throw new VerificationJobNotFoundException("Verification job not found exception");
        }
        VerificationJob verificationJob = optionalVerificationJob.get();
        return ResponseEntity.ok(new JobStatusResponse(job_id, verificationJob.getStatus(),
                verificationJob.getRetryCount(), 3));
    }
}
