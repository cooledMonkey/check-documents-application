package ru.example.check_documents_application.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationReport {
    @Id
    //@GeneratedValue(strategy = GenerationType.UUID)
    UUID id;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "job_id", nullable = false)
    VerificationJob job;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "document_id", nullable = false)
    Document document;
    @Column(nullable = false)
    String status;
    @ColumnTransformer(write = "?::jsonb")
    //private CryptoProCheckDocumentResponse cryptoproResponse;
    @Column(nullable = false, columnDefinition = "jsonb")
    String cryptoproResponse;
    @CreationTimestamp
    LocalDateTime createdAt;
}

