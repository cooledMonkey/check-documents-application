package ru.example.check_documents_application.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.TaskResponse;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.model.VerificationReport;
import ru.example.check_documents_application.service.impl.*;

import java.io.IOException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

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

    @PostMapping(value = "/documents")
    @Operation(summary = "Загрузка файлов", description = "Можно загрузить несколько файлов сразу")
    ResponseEntity<List<TaskResponse>> uploadFiles(@Parameter(description = "Все части multipart должны иметь название file")
                                   @RequestParam("file") MultipartFile[] multipartFiles) throws IOException, NoSuchAlgorithmException {
        List<TaskResponse> taskResponses = new ArrayList<>();
        VerificationJob vj = new VerificationJob();
        VerificationJob saveVerificationJob = verificationJobService.save(vj);
        for(MultipartFile elem: multipartFiles){
            Document document = new Document(elem.getOriginalFilename(), "", elem.getSize(), "",
                    "pending");
            document.setJob(saveVerificationJob);
            byte[] data = elem.getBytes();
            byte[] hash = MessageDigest.getInstance("MD5").digest(data);
            String checksum = new BigInteger(1, hash).toString(16);
            document.setHash(checksum);
            Document newDocument = documentService.saveDocument(document);
            kafkaProducerService.sendVerificationTask(newDocument.getId().toString(), elem);
            taskResponses.add(new TaskResponse("pending", elem.getOriginalFilename(), newDocument.getId().toString()));
        }
        return ResponseEntity.ok(taskResponses);
    }

//    @PostMapping(value = "/jobs")
//    @Operation(summary = "Проверка цифровой подписи xml файлов", description = "Можно загрузить несколько файлов сразу")
//    @ApiResponse(description = "Пока просто ответ с сервиса криптоПро")
//    ResponseEntity<List<TaskResponse>> checkFiles(@RequestBody List<String> documentIds) throws IOException {
//
//        return ResponseEntity.ok(taskResponses);
//    }

    @GetMapping(value = "/policy")
    @Operation(summary = "Настройки сервиса криптоПро")
    ResponseEntity<String> getPolicy(){
        return serviceCryptoPro.getPolicy();
    }
}

