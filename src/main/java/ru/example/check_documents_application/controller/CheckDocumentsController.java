package ru.example.check_documents_application.controller;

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
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.*;
import ru.example.check_documents_application.exception.NotSupportedContentFile;
import ru.example.check_documents_application.exception.UploadDocumentValidationException;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.service.impl.CheckDocumentsServiceImpl;
import ru.example.check_documents_application.service.impl.DocumentService;
import ru.example.check_documents_application.service.impl.UserServiceImpl;
import ru.example.check_documents_application.service.impl.VerificationJobService;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/v1/documents")
@RequiredArgsConstructor
public class CheckDocumentsController {
    @Autowired
    private final CheckDocumentsServiceImpl checkDocumentsService;
    @Autowired
    private final DocumentService documentService;
    @Autowired
    private final VerificationJobService verificationJobService;
    @Autowired
    private final UserServiceImpl userService;

    @SecurityRequirement(name = "BearerAuth")
    @PostMapping(value = "")
    @Tag(name = "Документы", description = "Работа с электронными документами")
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", description = "Документы успешно загружены", content =
            {@Content(mediaType = "application/json", schema = @Schema(implementation = UploadFilesResponse.class))})
    @Operation(summary = "Загрузка XML-документов")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации", content = {@Content(mediaType = "application/json",
            schema = @Schema(implementation = UploadDocumentsValidationResponse.class)
    )})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "415", description = "Неподдерживаемый тип файла", content = {@Content()})
    ResponseEntity<UploadFilesResponse> uploadFiles(@Parameter(description =
            "XML файлы для загрузки") @RequestParam("file") MultipartFile[] multipartFiles)
            throws IOException, NoSuchAlgorithmException, ServerException, InsufficientDataException,
            ErrorResponseException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        UploadDocumentsValidationResponse uploadDocumentsValidationResponse = new UploadDocumentsValidationResponse();
        uploadDocumentsValidationResponse.setError("Validation failed");
        if (multipartFiles.length > 10) {
            UploadDocumentsValidationItem validationItem = new UploadDocumentsValidationItem();
            validationItem.setField("none");
            validationItem.setErrorCode("NUMBER_OF_FILES_EXCEEDED");
            validationItem.setMessage("Number of files exceeds 10");
            uploadDocumentsValidationResponse.getDetails().add(validationItem);
            throw new UploadDocumentValidationException(uploadDocumentsValidationResponse);
        }
        List<TaskResponse> taskResponses = new ArrayList<>();
        int i = 0;
        for (MultipartFile elem : multipartFiles) {
            String type = elem.getContentType();
            if (!(type.equals("application/xml")||type.equals("text/xml"))) {
                throw new NotSupportedContentFile();
            }
            VerificationJob vj = new VerificationJob();
            vj.setStatus("pending");
            if (elem.getSize() > 20480) {
                UploadDocumentsValidationItem validationItem = new UploadDocumentsValidationItem();
                validationItem.setField("field[" + i + "]");
                validationItem.setErrorCode("FILE_SIZE_EXCEEDED");
                validationItem.setMessage("File size exceeds 20MB limit");
                uploadDocumentsValidationResponse.getDetails().add(validationItem);
            }
            Document document = new Document(elem.getOriginalFilename(), "", elem.getSize(), "",
                    "pending");
            VerificationJob saveVerificationJob = verificationJobService.save(vj, document.getUser());
            document.setJob(saveVerificationJob);
            byte[] data = elem.getBytes();
            byte[] hash = MessageDigest.getInstance("MD5").digest(data);
            String checksum = new BigInteger(1, hash).toString(16);
            document.setHash(checksum);
            Document newDocument = documentService.saveDocumentInMinio(document, elem.getInputStream());
            taskResponses.add(new TaskResponse("pending", elem.getOriginalFilename(), newDocument.getId()
                    .toString()));
            i++;
        }
        if (!uploadDocumentsValidationResponse.getDetails().isEmpty()) {
            throw new UploadDocumentValidationException(uploadDocumentsValidationResponse);
        }
        return ResponseEntity.created(URI.create("")).body(new UploadFilesResponse(taskResponses));
    }

    @SecurityRequirement(name = "BearerAuth")
    @DeleteMapping(value = "/{document_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удаление документа")
    @ApiResponse(responseCode = "204", description = "Документ удален", content = {@Content()})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "403", description = "Доступ запрещен", content = {@Content()})
    @ApiResponse(responseCode = "404", description = "Документ не найден", content = {@Content()})
    @Tag(name = "Документы", description = "Работа с электронными документами")
    public void deleteDocument(@PathVariable String document_id) throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException,
            XmlParserException, InternalException {
        documentService.delete(document_id, userService.getCurrentUser());
    }

    @SecurityRequirement(name = "BearerAuth")
    @PatchMapping(value = "/{document_id}/access")
    @Operation(summary = "Обновление времени доступа к документу")
    @ApiResponse(responseCode = "200", description = "Время доступа обновлено", content =
            {@Content(mediaType = "application/json", schema = @Schema(implementation = UpdateLastAccessResponse.class))})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "403", description = "Доступ запрещен", content = {@Content()})
    @ApiResponse(responseCode = "404", description = "Документ не найден", content = {@Content()})
    @Tag(name = "Документы", description = "Работа с электронными документами")
    public ResponseEntity<UpdateLastAccessResponse> updateLastAccess(@PathVariable String document_id) {
        Document document = documentService.updateLastAccess(document_id, userService.getCurrentUser());
        return ResponseEntity.ok(new UpdateLastAccessResponse(document_id, document.getLastAccessed()));
    }

    @SecurityRequirement(name = "BearerAuth")
    @GetMapping("/{document_id}/report")
    @Operation(summary = "Получение верификационного отчёта")
    @ApiResponse(responseCode = "200", description = "Верификационный отчёт", content =
            {@Content(mediaType = "application/json", schema = @Schema(implementation = VerificationReportResponse.class))})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "403", description = "Доступ запрещен", content = {@Content()})
    @ApiResponse(responseCode = "404", description = "Отчёт не найден", content = {@Content()})
    @Tag(name = "Документы", description = "Работа с электронными документами")
    public ResponseEntity<VerificationReportResponse> getVerifyReport(@PathVariable String document_id) {
        return ResponseEntity.ok(checkDocumentsService.getVerificationReport(document_id, userService.getCurrentUser()));
    }

//    @GetMapping(value = "/policy")
//    @Operation(summary = "Настройки сервиса криптоПро")
//    @Tag(name = "Документы", description = "Работа с электронными документами")
//    ResponseEntity<String> getPolicy() {
//        return checkDocumentsService.getPolicy();
//    }

    @SecurityRequirement(name = "BearerAuth")
    @GetMapping(value = "")
    @Tag(name = "История", description = "История операций с документами")
    @Operation(summary = "Получение истории документов")
    @ApiResponse(responseCode = "200", description = "История документов", content = {@Content(mediaType = "application/json",
            schema = @Schema(implementation = DocumentHistoryResponse.class))})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    public ResponseEntity<DocumentHistoryResponse> getDocumentHistory(
            @Parameter(description = "Поле для сортировки: date_asc (по дате возрастание), date_desc (по дате убывание)")
            @RequestParam(value = "sortByDate", required = false)
            @Schema(allowableValues = {"date_asc", "date_desc"})
            String sortByDate,
            @Parameter(description = "Поле для фильтрации: pending, Изменения не вносились, Изменения внесены, Некорректный файл")
            @RequestParam(value = "filterByStatus", required = false)
            @Schema(allowableValues = {"pending", "Изменения не вносились", "Изменения внесены", "Некорректный файл"})
            String sortByStatus,
            @Parameter(description = "Поиск по названию файла")
            @RequestParam(value = "search", required = false)
            String search,
            @Parameter(description = "Номер страницы")
            @Schema(defaultValue = "1")
            @RequestParam("page")
            Integer page,
            @Schema(defaultValue = "20")
            @Parameter(description = "Количество элементов на странице")
            @RequestParam("limit") Integer limit) {
        DocumentHistoryResponse documentHistoryResponse = new DocumentHistoryResponse(0L, page,
                limit, new ArrayList<>());
        Page<Document> pagesDocument = documentService.getReportHistory(sortByDate, sortByStatus, search, page, limit);
        pagesDocument.get().forEach(x ->
                documentHistoryResponse.getItems().add(new HistoryItem(x)));
        documentHistoryResponse.setTotal(pagesDocument.getTotalElements());
        return ResponseEntity.ok(documentHistoryResponse);
    }

    @SecurityRequirement(name = "BearerAuth")
    @GetMapping("/{document_id}/preview")
    @ApiResponse(responseCode = "200", description = "HTML представление документа", content = {@Content(mediaType = "text/html")})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @ApiResponse(responseCode = "403", description = "Доступ запрещен", content = {@Content()})
    @ApiResponse(responseCode = "404", description = "Документ не найден", content = {@Content()})
    @Tag(name = "Документы", description = "Работа с электронными документами")
    @Operation(summary = "Просмотр документа в HTML")
    public ResponseEntity<StringBuilder> getPreview(@PathVariable String document_id) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return ResponseEntity.ok(documentService.getDocumentFromS3(document_id, userService.getCurrentUser()));
    }
}

