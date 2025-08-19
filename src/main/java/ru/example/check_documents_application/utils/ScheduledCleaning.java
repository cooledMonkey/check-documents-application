package ru.example.check_documents_application.utils;

import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.example.check_documents_application.service.impl.DocumentService;
import ru.example.check_documents_application.service.impl.RevokedTokenService;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Component
@EnableScheduling
public class ScheduledCleaning {
    @Autowired
    RevokedTokenService revokedTokenService;
    @Autowired
    DocumentService documentService;

    @Scheduled(cron = "0 0 21 * * *")
    public void cleanExpiredDocuments() throws ServerException, InsufficientDataException, ErrorResponseException,
            IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        documentService.deleteExpiredDocuments();
    }

    @Scheduled(cron = "0 0 21 * * *")
    public void cleanExpiredTokens() {
        revokedTokenService.deleteExpiredTokens();
    }
}
