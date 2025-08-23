package ru.example.check_documents_application.exception;

import lombok.Getter;
import lombok.Setter;
import ru.example.check_documents_application.dto.UploadDocumentsValidationResponse;

@Setter
@Getter
public class UploadDocumentValidationException extends RuntimeException {
    public UploadDocumentsValidationResponse uploadDocumentsValidationResponse;
    public UploadDocumentValidationException(UploadDocumentsValidationResponse uploadDocumentsValidationResponse) {
        this.uploadDocumentsValidationResponse = uploadDocumentsValidationResponse;
    }
}
