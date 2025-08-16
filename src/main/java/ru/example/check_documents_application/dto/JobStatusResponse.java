package ru.example.check_documents_application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobStatusResponse {
    String jobId;
    String status;
    Integer retryCount;
    Integer maxRetry;
}
