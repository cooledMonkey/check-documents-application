package ru.example.check_documents_application.service.impl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.CryptoProCheckDocumentResponse;
import ru.example.check_documents_application.dto.VerificationTask;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.Notification;
import ru.example.check_documents_application.model.VerificationJob;
import ru.example.check_documents_application.model.VerificationReport;
import ru.example.check_documents_application.utils.CustomMultipartFile;

import java.io.IOException;
import java.time.Duration;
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
    @Autowired
    NotificationService notificationService;

    @RetryableTopic(attempts = "3", autoCreateTopics = "true",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            exclude = {NullPointerException.class}, traversingCauses = "true",
            dltStrategy = DltStrategy.NO_DLT,
            backoff = @Backoff(delay = 5000, multiplier = 2, maxDelay = 20000))
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @KafkaListener(topics = "verification-topic", groupId = "verification-group")
    public void processVerificationTask(VerificationTask task) throws IOException {
        MultipartFile mpf = (new CustomMultipartFile((task.getFiles()), task.getFileNames()));
        Document document = documentService.findById(task.getTaskId()).get();
        VerificationJob vj = document.getJob();
        try {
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
            vj.setStatus("completed");
            vj.setCompletedAt(LocalDateTime.now());
            verificationJobService.update(vj, document.getUser());
            Notification notification = new Notification();
            notification.setUser(document.getUser());
            notification.setMessage("Документ обработан, статус: " + document.getStatus());
            notification.setType("success");
            notification.setIssRead(false);
            notification.setCreatedAt(LocalDateTime.now());
            notification.setRelatedDocumentId(document);
            notificationService.save(notification);
        } catch (Throwable ex) {
            verificationJobService.update(setFailedStatus(vj), document.getUser());
            Notification notification = new Notification();
            notification.setUser(document.getUser());
            notification.setMessage("Ошбка при проверке документа");
            notification.setType("error");
            notification.setIssRead(false);
            notification.setCreatedAt(LocalDateTime.now());
            notification.setRelatedDocumentId(document);
            notificationService.save(notification);
            throw ex;
        }
    }

    private VerificationJob setFailedStatus(VerificationJob verificationJob) {
        Integer retryCount = verificationJob.getRetryCount();
        if (retryCount == 0 || retryCount == 1) {
            verificationJob.setStatus("pending");
            verificationJob.setNextRetryAt(LocalDateTime.now().plus(
                    Duration.ofSeconds(5L * retryCount * retryCount)));
            verificationJob.setRetryCount(retryCount + 1);
        } else if (retryCount == 2) {
            verificationJob.setStatus("failed");
            verificationJob.setRetryCount(retryCount + 1);
            verificationJob.setNextRetryAt(null);
        }
        return verificationJob;
    }

    private String getDocumentStatusFromMessage(String message) {
        if (message.equals("Подпись математически корректна. ")) {
            return "Изменения не вносились";
        } else if (message.equals("XML подпись недействительна. ")) {
            return "Изменения внесены";
        } else {
            return "Некорректный файл";
        }
    }
}
