package ru.example.check_documents_application.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.CryptoProCheckDocumentResponse;
import ru.example.check_documents_application.dto.VerificationTask;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.VerificationReport;
import ru.example.check_documents_application.utils.CustomMultipartFile;

import java.util.UUID;

@Service
@Slf4j
public class KafkaConsumerService {
    @Autowired
    CheckDocumentsServiceImpl checkDocumentsService;
    @Autowired
    VerificationReportService verificationReportService;
    @Autowired
    DocumentService documentService;

    @Transactional(propagation= Propagation.REQUIRES_NEW, readOnly=false)
    @KafkaListener(topics = "verification-topic", groupId = "verification-group")
    public void processVerificationTask(VerificationTask task) throws JsonProcessingException {
        log.info("Processing task: {}", task.getTaskId());
        MultipartFile mpf = (new CustomMultipartFile((task.getFiles()), task.getFileNames()));
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        String result = checkDocumentsService.sendCheckRequestToCryptoProSingle(mpf).block();
        String message = "";
        for (CryptoProCheckDocumentResponse.DocumentResult elem :
                objectMapper.readValue(result, CryptoProCheckDocumentResponse.class).results) {
            for (CryptoProCheckDocumentResponse.VerificationDetail detail : elem.verificationResults) {
                message = detail.getMessage();
            }
        }
        System.out.println(result);
        Document document = documentService.findById(task.getTaskId()).get();
        VerificationReport verificationReport = new VerificationReport();
        verificationReport.setId(UUID.randomUUID());
        verificationReport.setDocument(document);
        verificationReport.setStatus(message);
        verificationReport.setJob(document.getJob());
        verificationReport.setCryptoproResponse(result.substring(0, 150));
        try{
            verificationReportService.save(verificationReport);
        }
        catch(Exception ex){
            System.out.println("Exception!!!! " + ex.getMessage());
        }
    }
}
