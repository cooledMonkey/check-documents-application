package ru.example.check_documents_application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.example.check_documents_application.dto.DeletedDocumentId;
import ru.example.check_documents_application.model.Document;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID>,
        JpaSpecificationExecutor<Document> {
    @Query(value = "SELECT * FROM document WHERE original_name = ?1", nativeQuery = true)
    List<Document> findByDocumentName(String documentName);

    @Query(value = "DELETE FROM document WHERE expiry_date < now() RETURNING id, storage_path", nativeQuery = true)
    List<DeletedDocumentId> deleteExpiredDocuments();
}
