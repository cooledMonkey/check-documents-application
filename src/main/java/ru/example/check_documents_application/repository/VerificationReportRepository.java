package ru.example.check_documents_application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.example.check_documents_application.model.VerificationReport;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VerificationReportRepository extends JpaRepository<VerificationReport, UUID> {
    @Query(value = "SELECT * FROM verification_reports WHERE document_id = ?1", nativeQuery = true)
    public Optional<VerificationReport> findByDocumentId(UUID documentId);
}
