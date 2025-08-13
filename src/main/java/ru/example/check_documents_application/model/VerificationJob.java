package ru.example.check_documents_application.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Check(constraints = "status IN ('pending', 'processing', 'completed', 'failed')")
public class VerificationJob {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    User user;
    @Column(nullable = false)
    String status;
    @Column(nullable = false)
    Integer retryCount = 0;
    LocalDateTime nextRetryAt;
    @CreationTimestamp
    LocalDateTime createdAt;
    LocalDateTime startedAt;
    LocalDateTime completedAt;
    @Column(nullable = false)
    String cryptoproRequestId;
}

