package ru.example.check_documents_application.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.exception.AccessDeniedToDocument;
import ru.example.check_documents_application.exception.VerificationJobNotFoundException;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.repository.VerificationJobRepository;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationJobService {
    @Autowired
    private final VerificationJobRepository verificationJobRepository;
    @Autowired
    private final UserServiceImpl userService;

    public VerificationJob save(VerificationJob verificationJob, User user) {
        if (user == null) {
            user = userService.getCurrentUser();
        }
        verificationJob.setUser(user);
        verificationJob.setStatus(verificationJob.getStatus());
        return verificationJobRepository.save(verificationJob);
    }

    public VerificationJob update(VerificationJob verificationJob, User user) {
        if (!verificationJobRepository.existsById(verificationJob.getId())) {
            throw new VerificationJobNotFoundException("Verification job not found exception");
        }
        VerificationJob newVerificationJob = verificationJobRepository.findById(verificationJob.getId()).get();
        try {
            newVerificationJob.setStatus(verificationJob.getStatus());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        newVerificationJob.setUser(verificationJob.getUser());
        newVerificationJob.setCreatedAt(verificationJob.getCreatedAt());
        newVerificationJob.setCompletedAt(verificationJob.getCompletedAt());
        newVerificationJob.setRetryCount(verificationJob.getRetryCount());
        newVerificationJob.setNextRetryAt(verificationJob.getNextRetryAt());
        newVerificationJob.setStartedAt(verificationJob.getStartedAt());
        return save(newVerificationJob, user);
    }

    public VerificationJob findById(String id, User user) {
        Optional<VerificationJob> optionalVerificationJob = verificationJobRepository.findById(UUID.fromString(id));
        if (optionalVerificationJob.isEmpty()) {
            throw new VerificationJobNotFoundException("Verification job not found exception");
        }
        if(!Objects.equals(user.getId(), optionalVerificationJob.get().getUser().getId())){
            throw new AccessDeniedToDocument();
        }
        VerificationJob verificationJob = optionalVerificationJob.get();
        return optionalVerificationJob.get();
    }
}
