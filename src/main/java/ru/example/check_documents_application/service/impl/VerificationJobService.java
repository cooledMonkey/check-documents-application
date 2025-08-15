package ru.example.check_documents_application.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.exception.VerificationJobNotFoundException;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.repository.VerificationJobRepository;

@Service
public class VerificationJobService {
    @Autowired
    public VerificationJobRepository verificationJobRepository;
    @Autowired
    public UserServiceImpl userService;

    public VerificationJob save(VerificationJob verificationJob, User user){
        if(user == null){
            user = userService.getCurrentUser();
        }
        verificationJob.setUser(user);
        verificationJob.setStatus(verificationJob.getStatus());
        return verificationJobRepository.save(verificationJob);
    }

    public VerificationJob update(VerificationJob verificationJob, User user){
        if(!verificationJobRepository.existsById(verificationJob.getId())){
            throw new VerificationJobNotFoundException("Verification job not found exception");
        }
        VerificationJob newVerificationJob = verificationJobRepository.findById(verificationJob.getId()).get();
        try{
            newVerificationJob.setStatus(verificationJob.getStatus());
        }
        catch (RuntimeException e){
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
}
