package ru.example.check_documents_application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.ZonedDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VerificationReportResponse {
    private UUID id;
    private UUID documentId;
    private UUID jobId;
    private String status;
    private CryptoproResponseDto cryptoproResponse;

    //@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime createdAt;

    @JsonProperty("id")
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    @JsonProperty("document_id")
    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    @JsonProperty("job_id")
    public UUID getJobId() {
        return jobId;
    }

    public void setJobId(UUID jobId) {
        this.jobId = jobId;
    }

    @JsonProperty("status")
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}



@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
class CryptoproResponseDto {
    private String file;

    // Геттеры и сеттеры

    @JsonProperty("file")
    public String getFile() {
        return file;
    }

    public void setFile(String file) {
        this.file = file;
    }
}