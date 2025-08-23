package ru.example.check_documents_application.exception;

public class AccessDeniedToDocument extends RuntimeException {
    public AccessDeniedToDocument() {
        super("Access denied to document");
    }
}
