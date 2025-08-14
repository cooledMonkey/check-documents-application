package ru.example.check_documents_application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.example.check_documents_application.model.User;

import java.util.UUID;

@Repository
public interface VerificationReportRepository extends JpaRepository<User, UUID> { }
