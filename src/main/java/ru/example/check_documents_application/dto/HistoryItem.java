package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.example.check_documents_application.model.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class HistoryItem {
    @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
    UUID id;
    @Schema(example = "document_1.xml")
    String originalName;
    @Schema(example = "Изменения не вносились")
    String status;
    @Schema(example = "2025-08-13T10:30:00Z")
    LocalDateTime uploadedAt;

    public HistoryItem(Document document) {
        this.id = document.getId();
        this.originalName = document.getOriginalName();
        this.status = document.getStatus();
        this.uploadedAt = document.getUploadedAt();
    }
}
