package ru.example.check_documents_application.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Check(constraints = "status IN ('pending', 'processing', 'Изменения не вносились', 'Изменения внесены', " +
        "'Некорректный файл')")
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;
    @ManyToOne
    @JoinColumn(name = "job_id")
    VerificationJob job;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    User user;
    @Column(nullable = false)
    String originalName;
    @Column(nullable = false)
    String storagePath;
    @Column(nullable = false)
    Long fileSize;
    @Column(nullable = false)
    String hash;
    @Column(nullable = false)
    String status;
    @CreationTimestamp
    LocalDateTime uploadedAt;
    LocalDateTime lastAccessed;
    LocalDateTime expiryDate;
    @Column(columnDefinition = "INTERVAL")
    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    private Duration retentionPeriod;

    public Document(String originalName, String storagePath, Long fileSize, String hash,
                    String status) {
        this.originalName = originalName;
        this.storagePath = storagePath;
        this.fileSize = fileSize;
        this.hash = hash;
        this.status = status;
    }
}