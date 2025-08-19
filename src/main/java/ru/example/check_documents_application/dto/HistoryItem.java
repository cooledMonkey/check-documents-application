package ru.example.check_documents_application.dto;

import lombok.Data;
import ru.example.check_documents_application.model.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class HistoryItem {
    UUID id;
    String originalName;
    String status;
    LocalDateTime uploadedAt;

    public HistoryItem(Document document) {
        this.id = document.getId();
        this.originalName = document.getOriginalName();
        this.status = document.getStatus();
        this.uploadedAt = document.getUploadedAt();
    }
}
