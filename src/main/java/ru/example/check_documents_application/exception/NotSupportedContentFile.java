package ru.example.check_documents_application.exception;

public class NotSupportedContentFile extends RuntimeException {
    public NotSupportedContentFile() {
        super("Not supported content file");
    }
}
