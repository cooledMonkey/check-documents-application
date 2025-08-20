package ru.example.check_documents_application.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserLockedResponse {
    String error = "Account locked";
    LocalDateTime lockedUntil;
}
