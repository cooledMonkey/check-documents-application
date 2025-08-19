package ru.example.check_documents_application.service.impl;

import io.minio.*;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.dto.DeletedDocumentId;
import ru.example.check_documents_application.exception.DocumentNotFoundException;
import ru.example.check_documents_application.model.*;
import ru.example.check_documents_application.repository.DocumentRepository;
import ru.example.check_documents_application.utils.DocumentSpecification;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {
    @Autowired
    private final DocumentRepository documentRepository;
    @Autowired
    private final UserServiceImpl userService;
    @Autowired
    private final MinioClient minioClient;
    @Autowired
    private final VerificationReportService verificationReportService;
    @Autowired
    private final VerificationJobService verificationJobService;

    private final Duration retentionPeriod = Duration.ofDays(365 * 5);

    public Document saveDocumentInMinio(Document document, InputStream is) throws IOException, ServerException,
            InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {
        User user = userService.getCurrentUser();
        Document newDocument = new Document(document.getOriginalName(), "", document.getFileSize(),
                document.getHash(), document.getStatus());
        newDocument.setJob(document.getJob());
        newDocument.setUser(user);
        newDocument.setHash(document.getHash());
        newDocument.setStoragePath("user1" + newDocument.getUser().getId().toString());
        newDocument.setRetentionPeriod(retentionPeriod);
        newDocument.setUploadedAt(LocalDateTime.now());
        if (document.getLastAccessed() != null) {
            newDocument.setExpiryDate(document.getLastAccessed().plusSeconds(newDocument.getRetentionPeriod()
                    .get(ChronoUnit.SECONDS)));
        } else {
            newDocument.setExpiryDate(newDocument.getUploadedAt().plusSeconds(newDocument.getRetentionPeriod()
                    .get(ChronoUnit.SECONDS)));
        }
        Document savedDocument = documentRepository.save(newDocument);
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket("user1" + newDocument.getUser().getId().toString())
                        .object(savedDocument.getId().toString() + ".xml")
                        .stream(is, -1, 10485760)
                        .build());
        return savedDocument;
    }

    public Optional<Document> findById(String id) {
        UUID uuidId = UUID.fromString(id);
        return documentRepository.findById(uuidId);
    }

    public void delete(String id) {
        Optional<VerificationReport> verificationReport =
                verificationReportService.findByDocumentId(UUID.fromString(id));
        if (verificationReport.isPresent()) {
            verificationJobService.save(verificationReport.get().getJob(),
                    verificationReport.get().getDocument().getUser());
            verificationReportService.delete(verificationReport.get().getId().toString());
        }
        documentRepository.deleteById(UUID.fromString(id));
    }

    public Document updateLastAccess(String id) {
        if (!documentRepository.existsById(UUID.fromString(id))) {
            throw new DocumentNotFoundException("Document not found with id " + id);
        }
        Document document = documentRepository.findById(UUID.fromString(id)).get();
        document.setLastAccessed(LocalDateTime.now());
        if (document.getLastAccessed() != null) {
            document.setExpiryDate(document.getLastAccessed().plusSeconds(document.getRetentionPeriod()
                    .get(ChronoUnit.SECONDS)));
        } else {
            document.setExpiryDate(document.getUploadedAt().plusSeconds(document.getRetentionPeriod()
                    .get(ChronoUnit.SECONDS)));
        }
        return documentRepository.save(document);
    }

    @SuppressWarnings("removal")
    public Page<Document> getReportHistory(String sort, String search, Integer page, Integer limit) {
        Specification<Document> userIdSpecification =
                Specification.where(DocumentSpecification.hasUserId(userService.getCurrentUser().getId()));
        Specification<Document> documentNameAndUserIdSpecification =
                Specification.where(DocumentSpecification.hasOriginalName(search)).and(userIdSpecification);
        if (sort != null && search == null) {
            switch (sort) {
                case "date_asc" -> {
                    return documentRepository.findAll(userIdSpecification,
                            PageRequest.of(page, limit, Sort.Direction.ASC, "uploadedAt"));
                }
                case "date_desc" -> {
                    return documentRepository.findAll(userIdSpecification, PageRequest.of(page, limit,
                            Sort.Direction.DESC, "uploadedAt"));
                }
                case "status" -> {
                    return documentRepository.findAll(userIdSpecification, PageRequest.of(page, limit,
                            Sort.Direction.DESC, "status"));
                }
            }
        }
        if (search != null && sort == null) {
            return documentRepository.findAll(documentNameAndUserIdSpecification, PageRequest.of(page, limit));
        }
        if (search != null && sort != null) {
            Specification<Document> documentNameAndSpecification =
                    Specification.where(DocumentSpecification.hasOriginalName(search));
            switch (sort) {
                case "date_asc" -> {
                    return documentRepository.findAll(documentNameAndUserIdSpecification,
                            PageRequest.of(page, limit, Sort.Direction.ASC, "uploadedAt"));
                }
                case "date_desc" -> {
                    return documentRepository.findAll(documentNameAndUserIdSpecification, PageRequest.of(page,
                            limit, Sort.Direction.DESC, "uploadedAt"));
                }
                case "status" -> {
                    return documentRepository.findAll(documentNameAndUserIdSpecification, PageRequest.of(page,
                            limit, Sort.Direction.DESC, "status"));
                }
            }
        }
        return documentRepository.findAll(PageRequest.of(page, limit));
    }

    public Document update(Document document) {
        if (!documentRepository.existsById(document.getId())) {
            throw new DocumentNotFoundException("Document not found");
        }
        Document newDocument = documentRepository.findById(document.getId()).get();
        newDocument.setStatus(document.getStatus());
        return documentRepository.save(newDocument);
    }

    public StringBuilder getDocumentFromS3(String id) throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {
        Optional<Document> optionalDocument = documentRepository.findById(UUID.fromString(id));
        if (optionalDocument.isEmpty()) {
            throw new DocumentNotFoundException("Document not found");
        }
        Document document = optionalDocument.get();
        InputStream stream =
                minioClient.getObject(GetObjectArgs
                        .builder()
                        .bucket("user1" + document.getUser().getId().toString())
                        .object(document.getId() + ".xml")
                        .build());
        Scanner sc = new Scanner(stream);
        StringBuilder result = new StringBuilder(
                "<style>\n.multiline {\n  white-space: pre-wrap;\n}\n</style>\n<div class=\"multiline\">");
        while (sc.hasNext()) {
            result.append(sc.nextLine().replaceAll(">", "&gt;").replaceAll("<",
                            "&lt;")).append("\n");
        }
        result.append("</div>");
        return result;
    }

    public void deleteExpiredDocuments() throws ServerException, InsufficientDataException, ErrorResponseException,
            IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        List<DeletedDocumentId> expiredDocumentsIds = documentRepository.deleteExpiredDocuments();
        for (DeletedDocumentId elem : expiredDocumentsIds) {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(elem.getStoragePath())
                    .object(elem.getId().toString() + ".xml").build());
        }
    }
}
