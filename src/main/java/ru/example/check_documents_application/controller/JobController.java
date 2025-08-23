package ru.example.check_documents_application.controller;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.example.check_documents_application.dto.DocumentIdRequest;
import ru.example.check_documents_application.dto.JobIdResponse;
import ru.example.check_documents_application.dto.JobStatusResponse;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.CheckDocumentsServiceImpl;
import ru.example.check_documents_application.service.impl.UserServiceImpl;
import ru.example.check_documents_application.service.impl.VerificationJobService;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;

@RestController
@Tag(name = "Задачи проверки", description = "Управление процессами верификации")
@RequestMapping("/v1/jobs")
@RequiredArgsConstructor
public class JobController {
    @Autowired
    private final CheckDocumentsServiceImpl serviceCryptoPro;
    @Autowired
    private final VerificationJobService verificationJobService;
    @Autowired
    private final UserServiceImpl userService;

    Bandwidth limit = Bandwidth.classic(60, Refill.intervally(60, Duration.ofMinutes(1)));
    private final Bucket bucket = Bucket4j.builder().addLimit(limit).build();

    @SecurityRequirement(name = "BearerAuth")
    @PostMapping(value = "")
    @ApiResponse(responseCode = "202", description = "Задачи проверки созданы", content = {@Content(
            mediaType = "application/json", schema = @Schema(implementation = JobIdResponse.class))})
    @ApiResponse(responseCode = "400", description = "Неверный формат запроса", content = {@Content()})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "403", description = "Доступ запрещен", content = {@Content()})
    @ApiResponse(responseCode = "429", description = "Слишком много запросов", content = {@Content()})
    @Operation(summary = "Запуск проверки документов")
    ResponseEntity<JobIdResponse> checkFiles(@RequestBody DocumentIdRequest documentIds) throws IOException,
            ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        if (bucket.tryConsume(1)) {
            return ResponseEntity.accepted().body(serviceCryptoPro.sendVerificationJobToKafka(documentIds,
                    userService.getCurrentUser()));
        }
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }

    @SecurityRequirement(name = "BearerAuth")
    @GetMapping(value = "/{job_id}")
    @Operation(summary = "Статус задачи проверки")
    @ApiResponse(responseCode = "200", description = "Задачи проверки созданы", content = {@Content(
            mediaType = "application/json", schema = @Schema(implementation = JobStatusResponse.class))})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "403", description = "Доступ запрещен", content = {@Content()})
    @ApiResponse(responseCode = "404", description = "Задача не найдена", content = {@Content()})
    public ResponseEntity<JobStatusResponse> getJobStatus(
            @Parameter(description = "UUID задачи")
            @PathVariable String job_id) {
        VerificationJob verificationJob = verificationJobService.findById(job_id, userService.getCurrentUser());
        return ResponseEntity.ok(new JobStatusResponse(job_id, verificationJob.getStatus(),
                verificationJob.getRetryCount(), 3));
    }
}
