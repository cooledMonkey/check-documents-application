package ru.example.check_documents_application.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.VerificationTask;
import ru.example.check_documents_application.utils.CustomMultipartFile;

@Service
@Slf4j
public class KafkaConsumerService {
    @Autowired
    CheckDocumentsServiceImpl checkDocumentsService;

    @KafkaListener(topics = "verification-topic", groupId = "verification-group")
    public void processVerificationTask(VerificationTask task) throws JsonProcessingException {
        log.info("Processing task: {}", task.getTaskId());
        MultipartBodyBuilder mbb = new MultipartBodyBuilder();
        MultipartFile mpf = (new CustomMultipartFile((task.getFiles()), task.getFileNames()));
//        for (int i = 0; i < task.getFiles().size(); i++) {
//            byte[] fileBytes = task.getFiles().get(i);
//            CustomMultipartFile mf = new CustomMultipartFile(fileBytes, task.getFileNames().get(i));
//            String fileName = task.getFileNames().get(i);
//
//            // Проверяем подпись (без сохранения на диск)
//            boolean isValid = verifySignature(fileBytes, fileName);
//            log.info("File {} signature valid: {}", fileName, isValid);
//        }
        System.out.println(checkDocumentsService.checkDocument(mpf));
    }
}
