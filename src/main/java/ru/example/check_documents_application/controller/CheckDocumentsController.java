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
import ru.example.check_documents_application.service.impl.CheckDocumentsServiceImpl;

import java.io.IOException;
import java.util.List;

@RestController()
@Tag(name = "Взаимодействие с криптоПро")
public class CheckDocumentsController {
    @Autowired
    private CheckDocumentsServiceImpl serviceCryptoPro;

    @PostMapping(value = "/verify/signatures")
    @Operation(summary = "Проверка цифровой подписи xml файлов", description = "Можно загрузить несколько файлов сразу")
    @ApiResponse(description = "Пока просто ответ с сервиса криптоПро")
    ResponseEntity<List<CheckResult>> checkFile(@Parameter(description = "Все части multipart должны иметь название file")
                                   @RequestParam("file") MultipartFile[] multipartFiles) throws IOException {
        return ResponseEntity.ok(serviceCryptoPro.checkDocuments(multipartFiles));
    }

    @GetMapping(value = "/policy")
    @Operation(summary = "Настройки сервиса криптоПро")
    ResponseEntity<String> getPolicy(){
        return serviceCryptoPro.getPolicy();
    }
}

