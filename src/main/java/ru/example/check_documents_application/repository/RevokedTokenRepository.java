package ru.example.check_documents_application.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.example.check_documents_application.model.RevokedToken;

import java.util.UUID;

@Repository
public interface RevokedTokenRepository extends JpaRepository<RevokedToken, UUID> {
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM revoked_tokens WHERE expires_at > now()", nativeQuery = true)
    void deleteExpiredTokens();
}
