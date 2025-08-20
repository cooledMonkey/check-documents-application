package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class DocumentIdRequest {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    List<String> document_ids;
}
