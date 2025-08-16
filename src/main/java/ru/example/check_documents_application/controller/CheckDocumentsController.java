package ru.example.check_documents_application.controller;

import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.*;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.*;

import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "Взаимодействие с документами")
@RequiredArgsConstructor
public class CheckDocumentsController {
    @Autowired
    private final CheckDocumentsServiceImpl checkDocumentsService;
    @Autowired
    private final DocumentService documentService;
    @Autowired
    private final VerificationJobService verificationJobService;

    @PostMapping(value = "/documents")
    @Operation(summary = "Загрузка файлов", description = "Можно загрузить несколько файлов сразу")
    ResponseEntity<UploadFilesResponse> uploadFiles(@Parameter(description = "Все части multipart должны иметь название file")
                                                    @RequestParam("file") MultipartFile[] multipartFiles) throws IOException,
            NoSuchAlgorithmException, ServerException, InsufficientDataException, ErrorResponseException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<TaskResponse> taskResponses = new ArrayList<>();
        for (MultipartFile elem : multipartFiles) {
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
            taskResponses.add(new TaskResponse("pending", elem.getOriginalFilename(), newDocument.getId().toString()));
        }
        return ResponseEntity.ok(new UploadFilesResponse(taskResponses));
    }

    @DeleteMapping(value = "/documents/{document_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удаление документа")
    public void deleteDocument(@PathVariable String document_id) {
        documentService.delete(document_id);
    }

    @PatchMapping(value = "/documents/{document_id}/access")
    @Operation(summary = "Обновление времени доступа к документу")
    public ResponseEntity<UpdateLastAccessResponse> updateLastAccess(@PathVariable String document_id) {
        Document document = documentService.updateLastAccess(document_id);
        return ResponseEntity.ok(new UpdateLastAccessResponse(document_id, document.getLastAccessed()));
    }

    @GetMapping("/documents/{document_id}/report")
    @Operation(summary = "Получение отчета о проверке")
    public ResponseEntity<VerificationReportResponse> getVerifReport(@PathVariable String document_id) {
        return ResponseEntity.ok(checkDocumentsService.getVerificationReport(document_id));
    }

    @GetMapping(value = "/documents/policy")
    @Operation(summary = "Настройки сервиса криптоПро")
    ResponseEntity<String> getPolicy() {
        return checkDocumentsService.getPolicy();
    }
}

