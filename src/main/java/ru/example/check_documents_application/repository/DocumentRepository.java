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
    @Query(value = "DELETE FROM documents WHERE expiry_date < now() RETURNING id, storage_path", nativeQuery = true)
    List<DeletedDocumentId> deleteExpiredDocuments();
}
