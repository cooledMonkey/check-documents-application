package ru.example.check_documents_application.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.example.check_documents_application.model.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID>,
        JpaSpecificationExecutor<Document> {
    @Transactional
    @Query(value = "INSERT INTO document " +
            "(id, job_id, user_id, original_name, storage_path, file_size, hash, " +
            "status, uploaded_at,  last_accessed, expiry_date) " +
            "VALUES (gen_random_uuid (), ?1, ?2, ?3, ?4, " +
            "?5, ?6, ?7, NOW(),  " +
            "?8, ?9) RETURNING *", nativeQuery = true)
    public Document create(UUID jobId, Long userId, String originalName, String storagePath,
                           Long fileSize, String hash, String status, //Duration retentionPeriod,
                           LocalDateTime lastAccessed, LocalDateTime expiryDate);

    @Query(value = "SELECT * FROM document WHERE original_name = ?1", nativeQuery = true)
    public List<Document> findByDocumentName(String documentName);
}
