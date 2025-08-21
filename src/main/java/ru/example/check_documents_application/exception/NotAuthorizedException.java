package ru.example.check_documents_application.exception;

public class NotAuthorizedException extends RuntimeException {
    public NotAuthorizedException() {
        super("Требуется аутентификация");
    }
}
