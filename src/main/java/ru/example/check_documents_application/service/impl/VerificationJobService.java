package ru.example.check_documents_application.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.repository.VerificationJobRepository;

@Service
public class VerificationJobService {
    @Autowired
    public VerificationJobRepository verificationJobRepository;
    @Autowired
    public UserServiceImpl userService;

    public VerificationJob save(VerificationJob verificationJob){
        User user = userService.getCurrentUser();
        verificationJob.setUser(user);
        verificationJob.setStatus("pending");
        return verificationJobRepository.save(verificationJob);
    }
}
