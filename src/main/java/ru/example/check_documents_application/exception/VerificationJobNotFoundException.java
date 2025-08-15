package ru.example.check_documents_application.exception;

public class VerificationJobNotFoundException extends RuntimeException {
    public VerificationJobNotFoundException(String message) {
        super(message);
    }
}
