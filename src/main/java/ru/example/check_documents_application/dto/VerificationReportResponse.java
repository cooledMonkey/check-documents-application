package ru.example.check_documents_application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VerificationReportResponse {
    @Setter
    @Schema(example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID id;
    @Setter
    @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID documentId;
    @Setter
    @Schema(example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID jobId;
    @Setter
    @Schema(example = "Изменения не вносились")
    private String status;
    private CryptoproResponseDto cryptoproResponse;

    @Setter
    @Schema(example = "2025-08-13T10:35:00Z")
    private LocalDateTime createdAt;

    @JsonProperty("id")
    public UUID getId() {
        return id;
    }

    @JsonProperty("document_id")
    public UUID getDocumentId() {
        return documentId;
    }

    @JsonProperty("job_id")
    public UUID getJobId() {
        return jobId;
    }

    @JsonProperty("status")
    public String getStatus() {
        return status;
    }

    @JsonProperty("cryptopro_response")
    public CryptoproResponseDto getCryptoproResponse() {
        return cryptoproResponse;
    }

    public void setCryptoproResponse(String cryptoproResponse) {
        this.cryptoproResponse = new CryptoproResponseDto(cryptoproResponse);
    }

    @JsonProperty("created_at")
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}

@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
class CryptoproResponseDto {
    @Schema(example = "Тут должен быть файл json c отчетом от криптопро")
    private String file;

    @JsonProperty("file")
    public String getFile() {
        return file;
    }

}