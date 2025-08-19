package ru.example.check_documents_application.exception;

public class VerificationReportNotFoundException extends RuntimeException {
    public VerificationReportNotFoundException(String message) {
        super(message);
    }
}