package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadDocumentsValidationItem {
    @Schema(example = "files[0]")
    String field;
    @Schema(example = "FILE_SIZE_EXCEEDED")
    String errorCode;
    @Schema(example = "File size exceeds 20MB limit")
    String message;
}