package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import ru.example.check_documents_application.model.Notification;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
public class NotificationItem {
    @Schema(example = "0")
    Long id;
    @Schema(example = "Проверка документа завершена")
    String message;
    @Schema(example = "success")
    String type;
    @Schema(example = "true")
    Boolean isRead;
    @Schema(example = "2025-08-22T15:12:44.793Z")
    LocalDateTime createdAt;
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    Optional<UUID> relatedDocument;

    public NotificationItem(Notification notification) {
        this.id = notification.getId();
        this.message = notification.getMessage();
        this.type = notification.getType();
        this.isRead = notification.getIssRead();
        this.createdAt = notification.getCreatedAt();
        try{
            this.relatedDocument = Optional.of(notification.getRelatedDocumentId().getId());
        }catch (NullPointerException e){
            this.relatedDocument = Optional.empty();
        }
    }
}