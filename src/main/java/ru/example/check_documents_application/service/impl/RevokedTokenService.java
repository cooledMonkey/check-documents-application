package ru.example.check_documents_application.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.model.RevokedToken;
import ru.example.check_documents_application.repository.RevokedTokenRepository;

import java.util.UUID;

@Service
public class RevokedTokenService {
    @Autowired
    RevokedTokenRepository revokedTokenRepository;

    public RevokedToken save(RevokedToken revokedToken) {
        return revokedTokenRepository.save(revokedToken);
    }

    public boolean existsById(UUID id) {
        return revokedTokenRepository.existsById(id);
    }

    public void deleteExpiredTokens() {
        revokedTokenRepository.deleteExpiredTokens();
    }
}
