package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobStatusResponse {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    String jobId;
    @Schema(example = "pending")
    String status;
    @Schema(example = "0")
    Integer retryCount;
    @Schema(example = "3")
    Integer maxRetry;
}
