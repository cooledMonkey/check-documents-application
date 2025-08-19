package ru.example.check_documents_application.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.dto.VerificationTask;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {
    private final KafkaTemplate<String, VerificationTask> kafkaTemplate;

    public void sendVerificationTask(String taskId, byte[] fileBytes, String fileName){
        VerificationTask task = new VerificationTask(taskId, fileBytes, fileName);
        kafkaTemplate.send("verification-topic", task);
    }
}