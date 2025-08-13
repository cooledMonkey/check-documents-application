package ru.example.check_documents_application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CryptoProCheckDocumentResponse {
    @JsonProperty("Results")
    public List<DocumentResult> results;

    @JsonProperty("ResultsReportBase64")
    public String resultsReportBase64;

    @Getter
    @Setter
    public static class DocumentResult {
        @JsonProperty("SignedDocumentName")
        public String signedDocumentName;

        @JsonProperty("OriginalDocumentName")
        public String originalDocumentName;

        @JsonProperty("SignatureType")
        public String signatureType;

        @JsonProperty("VerificationTime")
        public String verificationTime;

        @JsonProperty("VerificationResults")
        public List<VerificationDetail> verificationResults;

        @JsonProperty("SignatureDocumentHash")
        public String signatureDocumentHash;

        @JsonProperty("CanExtractContent")
        public Boolean canExtractContent;
    }

    @Getter
    @Setter
    public static class VerificationDetail {
        @JsonProperty("Message")
        public String message;

        @JsonProperty("Result")
        public boolean result;

        @JsonProperty("SignerCertificate")
        public String signerCertificate;

        @JsonProperty("SignerCertificateInfo")
        public CertificateInfo signerCertificateInfo;

        @JsonProperty("AdditionalCertificatesInfo")
        public Object additionalCertificatesInfo;

        @JsonProperty("SignatureInfo")
        public Object signatureInfo;

        @JsonProperty("AdditionalCertificateResult")
        public Object additionalCertificateResult;
    }

    @Getter
    @Setter
    public static class CertificateInfo {
        @JsonProperty("SubjectName")
        public String subjectName;

        @JsonProperty("IssuerName")
        public String issuerName;

        @JsonProperty("NotBefore")
        public String notBefore;

        @JsonProperty("NotBeforeUTC")
        public String notBeforeUTC;

        @JsonProperty("NotAfter")
        public String notAfter;

        @JsonProperty("NotAfterUTC")
        public String notAfterUTC;

        @JsonProperty("SerialNumber")
        public String serialNumber;

        @JsonProperty("Thumbprint")
        public String thumbprint;

        @JsonProperty("PkNotBeforeUTC")
        public String pkNotBeforeUTC;

        @JsonProperty("PkNotAfterUTC")
        public String pkNotAfterUTC;

        @JsonProperty("KeyIdentifier")
        public String keyIdentifier;
    }
}

