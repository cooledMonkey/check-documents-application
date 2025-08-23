package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class UploadDocumentsValidationResponse {
    @Schema(example = "Validation failed")
    String error;
    List<UploadDocumentsValidationItem> details = new ArrayList<>();

}