package ru.example.check_documents_application.service.impl;


import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.repository.DocumentRepository;

import java.io.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import java.util.UUID;

@Service
public class DocumentService {
    @Autowired
    public DocumentRepository documentRepository;
    @Autowired
    public UserServiceImpl userService;

    @Autowired
    private MinioClient minioClient;

    public Document saveDocument(Document document, InputStream is) throws IOException, ServerException, InsufficientDataException,
            ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException,
            XmlParserException, InternalException {
        User user = userService.getCurrentUser();
        Document newDocument = new Document(document.getOriginalName(), "", document.getFileSize(),
                document.getHash(), document.getStatus());
        newDocument.setJob(document.getJob());
        newDocument.setUser(user);
        newDocument.setHash(document.getHash());
        newDocument.setStoragePath("user1" + newDocument.getUser().getId().toString());
        Document savedDocument = documentRepository.save(newDocument);
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket("user1" + newDocument.getUser().getId().toString())
                        .object(savedDocument.getId().toString() + ".xml")
                        .stream(is, -1, 10485760)
                        .build());
        return savedDocument;
    }

    public Optional<Document> findById(String id){
        UUID uuidId = UUID.fromString(id);
        return documentRepository.findById(uuidId);
    }
}
