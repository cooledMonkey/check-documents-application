package ru.example.check_documents_application.controller;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.*;
import ru.example.check_documents_application.exception.DocumentNotFoundException;
import ru.example.check_documents_application.exception.VerificationReportNotFoundException;
import ru.example.check_documents_application.exception.VerifyJobNotPending;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.*;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController(value = "/v1")
@Tag(name = "Взаимодействие с криптоПро")
public class CheckDocumentsController {
    @Autowired
    private CheckDocumentsServiceImpl serviceCryptoPro;
    @Autowired
    private KafkaProducerService kafkaProducerService;
    @Autowired
    private DocumentService documentService;
    @Autowired
    private VerificationJobService verificationJobService;
    @Autowired
    private MinioClient minioClient;
    @Autowired
    private VerificationReportService verificationReportService;

    @PostMapping(value = "/documents")
    @Operation(summary = "Загрузка файлов", description = "Можно загрузить несколько файлов сразу")
    ResponseEntity<UploadFilesResponse> uploadFiles(@Parameter(description = "Все части multipart должны иметь название file")
                                   @RequestParam("file") MultipartFile[] multipartFiles) throws IOException,
            NoSuchAlgorithmException, ServerException, InsufficientDataException, ErrorResponseException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<TaskResponse> taskResponses = new ArrayList<>();
        for(MultipartFile elem: multipartFiles){
            VerificationJob vj = new VerificationJob();
            vj.setStatus("pending");

            Document document = new Document(elem.getOriginalFilename(), "", elem.getSize(), "",
                    "pending");
            VerificationJob saveVerificationJob = verificationJobService.save(vj, document.getUser());
            document.setJob(saveVerificationJob);
            byte[] data = elem.getBytes();
            byte[] hash = MessageDigest.getInstance("MD5").digest(data);
            String checksum = new BigInteger(1, hash).toString(16);
            document.setHash(checksum);
            Document newDocument = documentService.saveDocument(document, elem.getInputStream());
            //kafkaProducerService.sendVerificationTask(newDocument.getId().toString(), elem);
            taskResponses.add(new TaskResponse("pending", elem.getOriginalFilename(), newDocument.getId().toString()));
        }
        return ResponseEntity.ok(new UploadFilesResponse(taskResponses));
    }

    @PostMapping(value = "/jobs")
    @Operation(summary = "Запуск проверки документов")
    ResponseEntity<JobIdResponse> checkFiles(@RequestBody DocumentIdRequest documentIds) throws IOException, ServerException,
            InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {
        List<String> jobIds = new ArrayList<String>();
        for(String elem: documentIds.getDocument_ids()){
            Optional<Document> optionalDocument = documentService.findById(elem);
            if(optionalDocument.isEmpty()){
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
                if(!document.getJob().getStatus().equals("pending")){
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

    @GetMapping("/documents/{document_id}/report")
    @Operation(summary = "Получение отчета о проверке")
    public ResponseEntity<VerificationReportResponse> getVerifReport(@PathVariable String document_id){
        VerificationReportResponse verificationReportResponse = new VerificationReportResponse();
        Optional<Document> optionalDocument = documentService.findById(document_id);
        if(optionalDocument.isEmpty()){
            throw new DocumentNotFoundException("Document not found with id");
        }
        Document document = optionalDocument.get();
        Optional<ru.example.check_documents_application.model.VerificationReport> optionalVerifyReport =
        verificationReportService.findByDocumentId(UUID.fromString(document_id));
        if(optionalVerifyReport.isEmpty()){
            throw new VerificationReportNotFoundException("Verification report not found");
        }
        ru.example.check_documents_application.model.VerificationReport verificationReport = optionalVerifyReport.get();
        verificationReportResponse.setDocumentId(document.getId());
        verificationReportResponse.setId(verificationReport.getId());
        verificationReportResponse.setJobId(document.getJob().getId());
        verificationReportResponse.setStatus(verificationReport.getStatus());

        verificationReportResponse.setCryptoproResponse(verificationReport.getCryptoproResponse());
        verificationReportResponse.setCreatedAt(verificationReport.getCreatedAt());
        return ResponseEntity.ok(verificationReportResponse);
    }

    @GetMapping(value = "/policy")
    @Operation(summary = "Настройки сервиса криптоПро")
    ResponseEntity<String> getPolicy(){
        return serviceCryptoPro.getPolicy();
    }
}

