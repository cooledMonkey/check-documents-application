package ru.example.check_documents_application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VerificationReportResponse {
    @Setter
    private UUID id;
    @Setter
    private UUID documentId;
    @Setter
    private UUID jobId;
    @Setter
    private String status;
    private CryptoproResponseDto cryptoproResponse;

    @Setter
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
    private String file;

    @JsonProperty("file")
    public String getFile() {
        return file;
    }

}