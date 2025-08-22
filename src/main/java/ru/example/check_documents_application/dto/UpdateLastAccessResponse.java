package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UpdateLastAccessResponse {
    @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
    String id;
    @Schema(example = "2025-08-13T10:30:00Z")
    LocalDateTime lastAccessedAt;
}
