package ru.example.check_documents_application.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.example.check_documents_application.exception.VerificationReportNotFoundException;
import ru.example.check_documents_application.model.VerificationReport;
import ru.example.check_documents_application.repository.VerificationReportRepository;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationReportService {
    @Autowired
    private final VerificationReportRepository verificationReportRepository;

    @Transactional(propagation=Propagation.REQUIRES_NEW, readOnly=false)
    public VerificationReport save(VerificationReport verificationReport){
        return verificationReportRepository.save(verificationReport);
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW, readOnly=false)
    public VerificationReport update(VerificationReport verificationReport){
        if(verificationReportRepository.existsById(verificationReport.getId())){
            throw new VerificationReportNotFoundException("Verification report does not exist with id " +
                    verificationReport.getId());
        }
        VerificationReport newVerificationReport = verificationReportRepository.findById(verificationReport.getId())
                .get();
        newVerificationReport.setJob(verificationReport.getJob());
        newVerificationReport.setDocument(verificationReport.getDocument());
        newVerificationReport.setStatus(verificationReport.getStatus());
        newVerificationReport.setCryptoproResponse(verificationReport.getCryptoproResponse());
        newVerificationReport.setCreatedAt(verificationReport.getCreatedAt());
        return verificationReportRepository.save(newVerificationReport);
    }
    public Optional<VerificationReport> findByDocumentId(UUID documentId){
        return verificationReportRepository.findByDocumentId(documentId);
    }
    public void delete(String id){
        verificationReportRepository.deleteById(UUID.fromString(id));
    }
}
