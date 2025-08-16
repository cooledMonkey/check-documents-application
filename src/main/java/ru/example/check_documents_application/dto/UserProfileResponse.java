package ru.example.check_documents_application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserProfileResponse {
    Long id;
    String email;
    String fullName;
    LocalDateTime createdAt;
}
