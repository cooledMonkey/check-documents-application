package ru.example.check_documents_application.exception;

import ru.example.check_documents_application.model.VerificationReport;

public class VerificationReportNotFoundException extends RuntimeException{
    public VerificationReportNotFoundException(String message){
        super(message);
    }
}