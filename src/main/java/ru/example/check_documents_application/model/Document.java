package ru.example.check_documents_application.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.antlr.v4.runtime.misc.Interval;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Check(constraints = "status IN ('Изменения не вносились', 'Изменения внесены', 'Некорректный файл')")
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
    @Column(name = "retention_period", columnDefinition = "interval", nullable = false)
    private Duration retentionPeriod;
    LocalDateTime lastAccessed;
    LocalDateTime expiryDate;
}