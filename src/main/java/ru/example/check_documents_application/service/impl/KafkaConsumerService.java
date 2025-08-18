package ru.example.check_documents_application.service.impl;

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
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.model.VerificationReport;
import ru.example.check_documents_application.utils.CustomMultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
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
    @Autowired
    VerificationJobService verificationJobService;

    @Transactional(propagation= Propagation.REQUIRES_NEW)
    @KafkaListener(topics = "verification-topic", groupId = "verification-group")
    public void processVerificationTask(VerificationTask task) throws IOException {
        MultipartFile mpf = (new CustomMultipartFile((task.getFiles()), task.getFileNames()));
        Document document = documentService.findById(task.getTaskId()).get();
        VerificationJob vj = document.getJob();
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

        VerificationReport verificationReport = new VerificationReport();
        verificationReport.setId(UUID.randomUUID());
        verificationReport.setDocument(document);
        verificationReport.setStatus(message);
        verificationReport.setJob(document.getJob());
        verificationReport.setCryptoproResponse(result);
        verificationReportService.save(verificationReport);

        document.setStatus(getDocumentStatusFromMessage(message));
        documentService.update(document);

        try{
            vj.setStatus("completed");
            vj.setCompletedAt(LocalDateTime.now());
            verificationJobService.update(vj, document.getUser());
        }
        catch(Exception ex){
            System.out.println("Exception!!!! " + ex.getMessage());
        }
    }

    private String getDocumentStatusFromMessage(String message){
        if (message.equals("Подпись математически корректна. ")) {
            return "Изменения не вносились";
        } else if (message.equals("XML подпись недействительна. ")) {
            return "Изменения внесены";
        } else {
            return "Некорректный файл";
        }
    }
}
