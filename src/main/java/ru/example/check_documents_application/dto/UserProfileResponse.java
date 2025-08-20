package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserProfileResponse {
    @Schema(example = "1")
    Long id;
    @Schema(example = "user@example.com")
    String email;
    @Schema(example = "Иванов Иван Иванович")
    String fullName;
    @Schema(example = "2025-08-01T09:00:00Z")
    LocalDateTime createdAt;
}
