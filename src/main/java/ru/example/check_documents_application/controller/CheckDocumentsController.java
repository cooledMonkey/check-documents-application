package ru.example.check_documents_application.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.CheckResult;
import ru.example.check_documents_application.dto.TaskResponse;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.CheckDocumentsServiceImpl;
import ru.example.check_documents_application.service.impl.DocumentService;
import ru.example.check_documents_application.service.impl.KafkaProducerService;
import ru.example.check_documents_application.service.impl.VerificationJobService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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

    @PostMapping(value = "/documents")
    @Operation(summary = "Проверка цифровой подписи xml файлов", description = "Можно загрузить несколько файлов сразу")
    @ApiResponse(description = "Пока просто ответ с сервиса криптоПро")
    ResponseEntity<List<TaskResponse>> checkFile(@Parameter(description = "Все части multipart должны иметь название file")
                                   @RequestParam("file") MultipartFile[] multipartFiles) throws IOException {
        List<TaskResponse> taskResponses = new ArrayList<>();
        VerificationJob vj = new VerificationJob();
        VerificationJob saveVerificationJob = verificationJobService.save(vj);
        for(MultipartFile elem: multipartFiles){
            Document document = new Document(elem.getOriginalFilename(), "", elem.getSize(), "",
                    "pending");
            document.setJob(saveVerificationJob);
            Document newDocument = documentService.saveDocument(document);
            //kafkaProducerService.sendVerificationTask(newDocument.getId().toString(), elem);
            taskResponses.add(new TaskResponse("pending", elem.getOriginalFilename(), newDocument.getId().toString()));
        }
        return ResponseEntity.ok(taskResponses);
    }

    @GetMapping(value = "/policy")
    @Operation(summary = "Настройки сервиса криптоПро")
    ResponseEntity<String> getPolicy(){
        return serviceCryptoPro.getPolicy();
    }
}

