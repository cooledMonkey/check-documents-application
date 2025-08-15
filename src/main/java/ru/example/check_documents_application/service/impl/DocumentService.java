package ru.example.check_documents_application.service.impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.repository.DocumentRepository;

import java.security.MessageDigest;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
public class DocumentService {
    @Autowired
    public DocumentRepository documentRepository;
    @Autowired
    public UserServiceImpl userService;

    public Document saveDocument(Document document){
        User user = userService.getCurrentUser();
        Document newDocument = new Document(document.getOriginalName(), "", document.getFileSize(),
                document.getHash(), document.getStatus());
        newDocument.setJob(document.getJob());
        newDocument.setUser(user);
        newDocument.setHash(document.getHash());
        return documentRepository.save(newDocument);
//                documentRepository.create(document.getJob().getId(), user.getId(), newDocument.getOriginalName(),
//                "", newDocument.getFileSize(),
//                newDocument.getHash(), "pending", //Duration.ofDays(365*5),
//                newDocument.getLastAccessed(), newDocument.getExpiryDate());
    }

    public Optional<Document> findById(String id){
        UUID uuidId = UUID.fromString(id);
        return documentRepository.findById(uuidId);
    }
}
